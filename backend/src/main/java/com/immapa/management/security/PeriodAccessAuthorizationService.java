package com.immapa.management.security;

import com.immapa.management.entity.CabinetPeriod;
import com.immapa.management.entity.PeriodAccessGrant;
import com.immapa.management.enums.AccessPermission;
import com.immapa.management.enums.UserRole;
import com.immapa.management.exception.ForbiddenException;
import com.immapa.management.exception.ResourceNotFoundException;
import com.immapa.management.repository.CabinetPeriodRepository;
import com.immapa.management.repository.PeriodAccessGrantRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Strict deny-by-default authorization service for cabinet period data.
 *
 * Rules:
 * - SEKJEN who owns the cabinet period (or holds OWNER grant) has full read/write access.
 * - Other SEKJEN users, READ_ONLY_USER (VIEWER), PENGURUS, and KETUA_UMUM have NO automatic access.
 * - Non-owner users may only perform GET/read operations if explicitly granted active permission
 *   in period_access_grants.
 * - KETUA_UMUM never automatically receives administrative or write privileges.
 */
@Service("periodAccess")
@RequiredArgsConstructor
public class PeriodAccessAuthorizationService {

    private final CabinetPeriodRepository cabinetPeriodRepository;
    private final PeriodAccessGrantRepository periodAccessGrantRepository;

    public boolean isSekjen(UserPrincipal user) {
        return user != null && user.isEnabled() && user.getRole() == UserRole.SEKJEN;
    }

    @Transactional(readOnly = true)
    public boolean isPeriodOwner(Long cabinetPeriodId, UserPrincipal user) {
        if (cabinetPeriodId == null || !isSekjen(user)) {
            return false;
        }

        CabinetPeriod period = cabinetPeriodRepository.findById(cabinetPeriodId).orElse(null);
        if (period == null) {
            return false;
        }

        if (period.getOwnerUser() != null && period.getOwnerUser().getId().equals(user.getId())) {
            return true;
        }

        return findActiveGrants(cabinetPeriodId, user).stream()
                .anyMatch(grant -> grant.getPermissionLevel() == AccessPermission.OWNER);
    }

    @Transactional(readOnly = true)
    public boolean canReadPeriod(Long cabinetPeriodId, UserPrincipal user) {
        if (cabinetPeriodId == null || user == null || !user.isEnabled()) {
            return false;
        }

        if (isPeriodOwner(cabinetPeriodId, user)) {
            return true;
        }

        return !findActiveGrants(cabinetPeriodId, user).isEmpty();
    }

    @Transactional(readOnly = true)
    public boolean canWritePeriod(Long cabinetPeriodId, UserPrincipal user) {
        return isPeriodOwner(cabinetPeriodId, user);
    }

    public void requireSekjen(UserPrincipal user) {
        if (!isSekjen(user)) {
            throw new ForbiddenException("Akses ditolak. Hanya SEKJEN yang memiliki hak administratif.");
        }
    }

    @Transactional(readOnly = true)
    public void requireReadPeriod(Long cabinetPeriodId, UserPrincipal user) {
        ensurePeriodExists(cabinetPeriodId);
        if (!canReadPeriod(cabinetPeriodId, user)) {
            throw new ForbiddenException("Akses ditolak. Anda tidak memiliki izin melihat data periode kabinet ini.");
        }
    }

    @Transactional(readOnly = true)
    public void requireWritePeriod(Long cabinetPeriodId, UserPrincipal user) {
        ensurePeriodExists(cabinetPeriodId);
        if (!canWritePeriod(cabinetPeriodId, user)) {
            throw new ForbiddenException("Akses ditolak. Hanya SEKJEN pemilik periode yang dapat mengubah data ini.");
        }
    }

    @Transactional(readOnly = true)
    public List<Long> resolveReadablePeriodIds(Long requestedPeriodId, UserPrincipal user) {
        if (requestedPeriodId != null) {
            requireReadPeriod(requestedPeriodId, user);
            return List.of(requestedPeriodId);
        }
        return cabinetPeriodRepository.findAll().stream()
                .map(CabinetPeriod::getId)
                .filter(id -> canReadPeriod(id, user))
                .toList();
    }

    private void ensurePeriodExists(Long cabinetPeriodId) {
        if (cabinetPeriodId == null || !cabinetPeriodRepository.existsById(cabinetPeriodId)) {
            throw new ResourceNotFoundException("Periode kabinet tidak ditemukan.");
        }
    }

    private List<PeriodAccessGrant> findActiveGrants(Long cabinetPeriodId, UserPrincipal user) {
        return periodAccessGrantRepository.findActiveGrantsForUser(
                cabinetPeriodId,
                user.getId(),
                user.getUsername(),
                user.getEmail()
        );
    }
}
