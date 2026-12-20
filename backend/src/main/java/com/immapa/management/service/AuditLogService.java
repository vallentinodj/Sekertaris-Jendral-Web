package com.immapa.management.service;

import com.immapa.management.entity.AccessAuditLog;
import com.immapa.management.entity.CabinetPeriod;
import com.immapa.management.entity.User;
import com.immapa.management.enums.AccessAuditAction;
import com.immapa.management.repository.AccessAuditLogRepository;
import com.immapa.management.repository.UserRepository;
import com.immapa.management.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Records audit logs for important domain activities in access_audit_logs.
 */
@Service
@RequiredArgsConstructor
public class AuditLogService {

    private final AccessAuditLogRepository accessAuditLogRepository;
    private final UserRepository userRepository;

    @Transactional
    public void log(
            CabinetPeriod cabinetPeriod,
            AccessAuditAction action,
            UserPrincipal actorPrincipal,
            String targetIdentifier,
            String description
    ) {
        if (cabinetPeriod == null) {
            return;
        }

        User actor = actorPrincipal != null
                ? userRepository.findById(actorPrincipal.getId()).orElse(null)
                : null;

        AccessAuditLog entry = AccessAuditLog.builder()
                .cabinetPeriod(cabinetPeriod)
                .action(action)
                .actorUser(actor)
                .targetIdentifier(truncate(targetIdentifier, 150))
                .description(description)
                .build();

        accessAuditLogRepository.save(entry);
    }

    private String truncate(String value, int maxLength) {
        if (value == null) {
            return "SYSTEM";
        }
        return value.length() <= maxLength ? value : value.substring(0, maxLength);
    }
}
