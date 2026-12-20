package com.immapa.management.repository;

import com.immapa.management.entity.CabinetPeriod;
import com.immapa.management.enums.PeriodStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;

public interface CabinetPeriodRepository extends JpaRepository<CabinetPeriod, Long>, JpaSpecificationExecutor<CabinetPeriod> {
    Optional<CabinetPeriod> findByIsActiveTrue();
    Optional<CabinetPeriod> findByName(String name);
    boolean existsByNameIgnoreCase(String name);
    boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);
    List<CabinetPeriod> findByStatusOrderByStartYearDesc(PeriodStatus status);
    List<CabinetPeriod> findAllByOrderByStartYearDesc();
}
