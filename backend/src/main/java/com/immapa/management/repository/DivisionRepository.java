package com.immapa.management.repository;

import com.immapa.management.entity.Division;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;

public interface DivisionRepository extends JpaRepository<Division, Long>, JpaSpecificationExecutor<Division> {
    List<Division> findByCabinetPeriodId(Long cabinetPeriodId);
    List<Division> findByCabinetPeriodIdAndActiveTrue(Long cabinetPeriodId);
    boolean existsByCabinetPeriodIdAndNameIgnoreCase(Long cabinetPeriodId, String name);
    boolean existsByCabinetPeriodIdAndNameIgnoreCaseAndIdNot(Long cabinetPeriodId, String name, Long id);
}
