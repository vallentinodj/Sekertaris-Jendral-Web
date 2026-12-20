package com.immapa.management.service;

import com.immapa.management.dto.access.AccessPermissionRequest;
import com.immapa.management.dto.access.AccessPermissionResponse;
import com.immapa.management.dto.common.PagedResponse;
import com.immapa.management.entity.AccessAuditLog;
import com.immapa.management.entity.CabinetPeriod;
import com.immapa.management.entity.PeriodAccessGrant;
import com.immapa.management.entity.User;
import com.immapa.management.enums.AccessAuditAction;
import com.immapa.management.enums.AccessPermission;
import com.immapa.management.enums.UserRole;
import com.immapa.management.exception.BusinessValidationException;
import com.immapa.management.exception.ConflictException;
import com.immapa.management.exception.ResourceNotFoundException;
import com.immapa.management.repository.AccessAuditLogRepository;
import com.immapa.management.repository.CabinetPeriodRepository;
import com.immapa.management.repository.PeriodAccessGrantRepository;
import com.immapa.management.repository.UserRepository;
import com.immapa.management.security.PeriodAccessAuthorizationService;
import com.immapa.management.security.UserPrincipal;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AccessPermissionService {

    private final PeriodAccessGrantRepository grantRepository;
    private final AccessAuditLogRepository auditLogRepository;
    private final CabinetPeriodRepository cabinetPeriodRepository;
    private final UserRepository userRepository;
    private final PeriodAccessAuthorizationService periodAccess;

    @Transactional(readOnly = true)
    public PagedResponse<AccessPermissionResponse> getAll(
            Long cabinetPeriodId,
            Boolean activeOnly,
            Pageable pageable,
            UserPrincipal principal
    ) {
        List<Long> readablePeriodIds = periodAccess.resolveReadablePeriodIds(cabinetPeriodId, principal);
        if (readablePeriodIds.isEmpty()) {
            return PagedResponse.from(Page.empty(pageable));
        }

        Specification<PeriodAccessGrant> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(root.get("cabinetPeriod").get("id").in(readablePeriodIds));

            if (Boolean.TRUE.equals(activeOnly)) {
                predicates.add(cb.isTrue(root.get("active")));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };

        Page<AccessPermissionResponse> page = grantRepository.findAll(spec, pageable)
                .map(this::toResponse);
        return PagedResponse.from(page);
    }

    @Transactional
    public AccessPermissionResponse grantAccess(AccessPermissionRequest request, UserPrincipal principal) {
        periodAccess.requireWritePeriod(request.getCabinetPeriodId(), principal);

        CabinetPeriod period = cabinetPeriodRepository.findById(request.getCabinetPeriodId())
                .orElseThrow(() -> new ResourceNotFoundException("Periode kabinet tidak ditemukan."));

        String identifier = request.getGranteeIdentifier().trim();
        User grantee = userRepository.findByUsername(identifier)
                .or(() -> userRepository.findByEmail(identifier))
                .orElseThrow(() -> new ResourceNotFoundException("Pengguna penerima akses tidak ditemukan."));

        if (grantee.getId().equals(principal.getId())) {
            throw new BusinessValidationException("Anda tidak perlu memberikan akses ke akun Anda sendiri.");
        }

        if (grantee.getRole() != UserRole.SEKJEN) {
            throw new BusinessValidationException("Akses READ_ONLY antarperiode hanya dapat diberikan kepada pengguna dengan peran SEKJEN.");
        }

        AccessPermission permissionLevel = request.getPermissionLevel() != null
                ? request.getPermissionLevel()
                : AccessPermission.READ_ONLY;

        if (permissionLevel != AccessPermission.READ_ONLY) {
            throw new BusinessValidationException("Pemberian akses lintas periode hanya diperbolehkan dengan level READ_ONLY.");
        }

        boolean alreadyActive = grantRepository.findByCabinetPeriodIdAndActiveTrue(period.getId()).stream()
                .anyMatch(g -> g.getGranteeUser() != null && g.getGranteeUser().getId().equals(grantee.getId()));
        if (alreadyActive) {
            throw new ConflictException("Pengguna ini sudah memiliki akses aktif pada periode kabinet tersebut.");
        }

        User grantor = userRepository.findById(principal.getId()).orElse(null);

        PeriodAccessGrant grant = PeriodAccessGrant.builder()
                .cabinetPeriod(period)
                .granteeIdentifier(grantee.getUsername())
                .granteeUser(grantee)
                .permissionLevel(AccessPermission.READ_ONLY)
                .active(true)
                .grantedBy(grantor)
                .build();

        PeriodAccessGrant saved = grantRepository.save(grant);

        auditLogRepository.save(AccessAuditLog.builder()
                .periodAccessGrant(saved)
                .cabinetPeriod(period)
                .action(AccessAuditAction.GRANTED)
                .actorUser(grantor)
                .targetIdentifier(grantee.getUsername())
                .description("Memberikan akses READ_ONLY periode '" + period.getName() + "' kepada '" + grantee.getUsername() + "'.")
                .build());

        return toResponse(saved);
    }

    @Transactional
    public void revokeAccess(Long id, UserPrincipal principal) {
        PeriodAccessGrant grant = grantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Izin akses periode tidak ditemukan."));

        periodAccess.requireWritePeriod(grant.getCabinetPeriod().getId(), principal);

        if (!Boolean.TRUE.equals(grant.getActive())) {
            throw new BusinessValidationException("Izin akses ini sudah dicabut sebelumnya.");
        }

        grant.setActive(false);
        grant.setRevokedAt(LocalDateTime.now());
        PeriodAccessGrant saved = grantRepository.save(grant);

        User actor = userRepository.findById(principal.getId()).orElse(null);
        auditLogRepository.save(AccessAuditLog.builder()
                .periodAccessGrant(saved)
                .cabinetPeriod(saved.getCabinetPeriod())
                .action(AccessAuditAction.REVOKED)
                .actorUser(actor)
                .targetIdentifier(saved.getGranteeIdentifier())
                .description("Mencabut akses READ_ONLY periode '" + saved.getCabinetPeriod().getName() + "' dari '" + saved.getGranteeIdentifier() + "'.")
                .build());
    }

    private AccessPermissionResponse toResponse(PeriodAccessGrant grant) {
        User grantee = grant.getGranteeUser();
        User grantedBy = grant.getGrantedBy();
        return AccessPermissionResponse.builder()
                .id(grant.getId())
                .cabinetPeriodId(grant.getCabinetPeriod().getId())
                .cabinetPeriodName(grant.getCabinetPeriod().getName())
                .granteeIdentifier(grant.getGranteeIdentifier())
                .granteeUserId(grantee != null ? grantee.getId() : null)
                .granteeFullName(grantee != null ? grantee.getFullName() : null)
                .permissionLevel(grant.getPermissionLevel())
                .active(grant.getActive())
                .grantedByUserId(grantedBy != null ? grantedBy.getId() : null)
                .grantedByName(grantedBy != null ? grantedBy.getFullName() : null)
                .grantedAt(grant.getGrantedAt())
                .revokedAt(grant.getRevokedAt())
                .build();
    }
}
