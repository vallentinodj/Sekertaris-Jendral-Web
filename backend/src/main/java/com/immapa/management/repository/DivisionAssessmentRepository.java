package com.immapa.management.repository;

import com.immapa.management.entity.DivisionAssessment;
import com.immapa.management.enums.AwardQuarter;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;

public interface DivisionAssessmentRepository extends JpaRepository<DivisionAssessment, Long>, JpaSpecificationExecutor<DivisionAssessment> {
    List<DivisionAssessment> findByCabinetPeriodIdAndQuarter(Long cabinetPeriodId, AwardQuarter quarter);
    boolean existsByCabinetPeriodIdAndDivisionIdAndQuarter(Long cabinetPeriodId, Long divisionId, AwardQuarter quarter);
    boolean existsByCabinetPeriodIdAndDivisionIdAndQuarterAndIdNot(Long cabinetPeriodId, Long divisionId, AwardQuarter quarter, Long id);
}
