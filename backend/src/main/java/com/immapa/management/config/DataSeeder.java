package com.immapa.management.config;

import com.immapa.management.entity.User;
import com.immapa.management.enums.UserRole;
import com.immapa.management.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.seed.sekjen.username}")
    private String sekjenUsername;

    @Value("${app.seed.sekjen.email}")
    private String sekjenEmail;

    @Value("${app.seed.sekjen.password}")
    private String sekjenPassword;

    @Value("${app.seed.sekjen.full-name}")
    private String sekjenFullName;

    @Override
    @Transactional
    public void run(String... args) {
        boolean hasActiveSekjen = !userRepository.findByRoleAndActiveTrue(UserRole.SEKJEN).isEmpty();
        if (hasActiveSekjen) {
            return;
        }

        if (userRepository.existsByUsername(sekjenUsername) || userRepository.existsByEmail(sekjenEmail)) {
            return;
        }

        User sekjen = User.builder()
                .username(sekjenUsername)
                .email(sekjenEmail)
                .passwordHash(passwordEncoder.encode(sekjenPassword))
                .fullName(sekjenFullName)
                .role(UserRole.SEKJEN)
                .active(true)
                .build();

        userRepository.save(sekjen);
        log.info("Initial SEKJEN account seeded: username='{}', email='{}'", sekjenUsername, sekjenEmail);
    }
}
