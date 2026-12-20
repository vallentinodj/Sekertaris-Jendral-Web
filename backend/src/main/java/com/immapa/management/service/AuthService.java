package com.immapa.management.service;

import com.immapa.management.dto.auth.*;
import com.immapa.management.entity.RefreshToken;
import com.immapa.management.entity.User;
import com.immapa.management.exception.BadRequestException;
import com.immapa.management.exception.UnauthorizedException;
import com.immapa.management.repository.RefreshTokenRepository;
import com.immapa.management.repository.UserRepository;
import com.immapa.management.security.JwtTokenProvider;
import com.immapa.management.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final JwtTokenProvider jwtTokenProvider;

    @Transactional
    public AuthTokenResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsernameOrEmail(), request.getPassword())
        );

        UserPrincipal principal = (UserPrincipal) authentication.getPrincipal();
        User user = userRepository.findById(principal.getId())
                .orElseThrow(() -> new UnauthorizedException("Akun pengguna tidak ditemukan."));

        if (!Boolean.TRUE.equals(user.getActive())) {
            throw new UnauthorizedException("Akun pengguna tidak aktif.");
        }

        return issueTokensForUser(user, principal);
    }

    @Transactional
    public AuthTokenResponse refresh(RefreshTokenRequest request) {
        String tokenHash = jwtTokenProvider.hashToken(request.getRefreshToken());
        RefreshToken existingToken = refreshTokenRepository.findByTokenHash(tokenHash)
                .orElseThrow(() -> new UnauthorizedException("Refresh token tidak valid."));

        if (Boolean.TRUE.equals(existingToken.getRevoked()) || existingToken.isExpired()) {
            throw new UnauthorizedException("Refresh token sudah dicabut atau kedaluwarsa.");
        }

        User user = existingToken.getUser();
        if (!Boolean.TRUE.equals(user.getActive())) {
            throw new UnauthorizedException("Akun pengguna tidak aktif.");
        }

        existingToken.setRevoked(true);
        existingToken.setRevokedAt(LocalDateTime.now());
        refreshTokenRepository.save(existingToken);

        return issueTokensForUser(user, new UserPrincipal(user));
    }

    @Transactional
    public void logout(LogoutRequest request, UserPrincipal principal) {
        LocalDateTime now = LocalDateTime.now();

        if (request != null && StringUtils.hasText(request.getRefreshToken())) {
            String tokenHash = jwtTokenProvider.hashToken(request.getRefreshToken());
            refreshTokenRepository.findByTokenHash(tokenHash).ifPresent(token -> {
                if (!Boolean.TRUE.equals(token.getRevoked())) {
                    token.setRevoked(true);
                    token.setRevokedAt(now);
                    refreshTokenRepository.save(token);
                }
            });
            return;
        }

        if (principal != null) {
            refreshTokenRepository.revokeAllActiveByUserId(principal.getId(), now);
            return;
        }

        throw new BadRequestException("Refresh token atau sesi login diperlukan untuk logout.");
    }

    @Transactional(readOnly = true)
    public UserProfileResponse getCurrentUser(UserPrincipal principal) {
        if (principal == null) {
            throw new UnauthorizedException("Autentikasi diperlukan.");
        }
        User user = userRepository.findById(principal.getId())
                .orElseThrow(() -> new UnauthorizedException("Akun pengguna tidak ditemukan."));
        return toUserProfile(user);
    }

    private AuthTokenResponse issueTokensForUser(User user, UserPrincipal principal) {
        String accessToken = jwtTokenProvider.generateAccessToken(principal);
        String rawRefreshToken = jwtTokenProvider.generateOpaqueRefreshToken();
        String refreshTokenHash = jwtTokenProvider.hashToken(rawRefreshToken);

        LocalDateTime expiresAt = LocalDateTime.now()
                .plus(jwtTokenProvider.getRefreshTokenExpirationMs(), ChronoUnit.MILLIS);

        RefreshToken refreshToken = RefreshToken.builder()
                .user(user)
                .tokenHash(refreshTokenHash)
                .expiresAt(expiresAt)
                .revoked(false)
                .build();
        refreshTokenRepository.save(refreshToken);

        return AuthTokenResponse.builder()
                .accessToken(accessToken)
                .refreshToken(rawRefreshToken)
                .tokenType("Bearer")
                .expiresIn(jwtTokenProvider.getAccessTokenExpirationSeconds())
                .user(toUserProfile(user))
                .build();
    }

    private UserProfileResponse toUserProfile(User user) {
        return UserProfileResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .fullName(user.getFullName())
                .role(user.getRole())
                .active(user.getActive())
                .build();
    }
}
