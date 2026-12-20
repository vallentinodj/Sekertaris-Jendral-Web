package com.immapa.management.repository;

import com.immapa.management.entity.Aspiration;
import com.immapa.management.enums.AspirationCategory;
import com.immapa.management.enums.AspirationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;

public interface AspirationRepository extends JpaRepository<Aspiration, Long>, JpaSpecificationExecutor<Aspiration> {
    List<Aspiration> findByCabinetPeriodIdOrderBySubmittedAtDesc(Long cabinetPeriodId);
    List<Aspiration> findByCabinetPeriodIdAndCategoryOrderBySubmittedAtDesc(Long cabinetPeriodId, AspirationCategory category);
    List<Aspiration> findByCabinetPeriodIdAndStatusOrderBySubmittedAtDesc(Long cabinetPeriodId, AspirationStatus status);
    Page<Aspiration> findByAspirationFormIdOrderBySubmittedAtDesc(Long aspirationFormId, Pageable pageable);
    long countByCabinetPeriodIdAndStatus(Long cabinetPeriodId, AspirationStatus status);
    long countByAspirationFormId(Long aspirationFormId);
}
