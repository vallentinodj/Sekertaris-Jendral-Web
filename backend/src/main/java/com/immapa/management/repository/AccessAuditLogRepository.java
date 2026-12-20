package com.immapa.management.repository;

import com.immapa.management.entity.AccessAuditLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AccessAuditLogRepository extends JpaRepository<AccessAuditLog, Long> {
    List<AccessAuditLog> findByCabinetPeriodIdOrderByCreatedAtDesc(Long cabinetPeriodId);
}
