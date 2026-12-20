package com.immapa.management.repository;

import com.immapa.management.entity.PeriodAccessGrant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PeriodAccessGrantRepository extends JpaRepository<PeriodAccessGrant, Long>, JpaSpecificationExecutor<PeriodAccessGrant> {
    List<PeriodAccessGrant> findByCabinetPeriodIdOrderByGrantedAtDesc(Long cabinetPeriodId);
    List<PeriodAccessGrant> findByCabinetPeriodIdAndActiveTrue(Long cabinetPeriodId);

    @Query("""
            SELECT g FROM PeriodAccessGrant g
            WHERE g.cabinetPeriod.id = :periodId
              AND g.active = true
              AND g.revokedAt IS NULL
              AND (
                    (g.granteeUser IS NOT NULL AND g.granteeUser.id = :userId)
                    OR LOWER(g.granteeIdentifier) = LOWER(:username)
                    OR LOWER(g.granteeIdentifier) = LOWER(:email)
              )
            """)
    List<PeriodAccessGrant> findActiveGrantsForUser(
            @Param("periodId") Long periodId,
            @Param("userId") Long userId,
            @Param("username") String username,
            @Param("email") String email
    );
}
