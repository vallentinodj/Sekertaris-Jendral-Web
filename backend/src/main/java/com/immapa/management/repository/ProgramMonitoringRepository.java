package com.immapa.management.repository;

import com.immapa.management.entity.ProgramMonitoring;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;

public interface ProgramMonitoringRepository extends JpaRepository<ProgramMonitoring, Long>, JpaSpecificationExecutor<ProgramMonitoring> {
    List<ProgramMonitoring> findByWorkProgramId(Long workProgramId);
    List<ProgramMonitoring> findByDivisionId(Long divisionId);
    List<ProgramMonitoring> findByWorkProgramCabinetPeriodIdAndDivisionId(Long cabinetPeriodId, Long divisionId);
    List<ProgramMonitoring> findByWorkProgramCabinetPeriodIdOrderByMonitoringDateDesc(Long cabinetPeriodId);
}
