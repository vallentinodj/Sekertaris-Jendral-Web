package com.immapa.management.repository;

import com.immapa.management.entity.WorkProgram;
import com.immapa.management.enums.WorkProgramStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;

public interface WorkProgramRepository extends JpaRepository<WorkProgram, Long>, JpaSpecificationExecutor<WorkProgram> {
    List<WorkProgram> findByCabinetPeriodIdOrderByScheduledDateAsc(Long cabinetPeriodId);
    List<WorkProgram> findByCabinetPeriodIdAndStatus(Long cabinetPeriodId, WorkProgramStatus status);
    List<WorkProgram> findByDivisionId(Long divisionId);
    long countByCabinetPeriodIdAndStatus(Long cabinetPeriodId, WorkProgramStatus status);
}
