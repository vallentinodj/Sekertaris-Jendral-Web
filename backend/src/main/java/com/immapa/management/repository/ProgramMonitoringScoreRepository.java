package com.immapa.management.repository;

import com.immapa.management.entity.ProgramMonitoringScore;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProgramMonitoringScoreRepository extends JpaRepository<ProgramMonitoringScore, Long> {
    List<ProgramMonitoringScore> findByProgramMonitoringId(Long programMonitoringId);
    void deleteByProgramMonitoringId(Long programMonitoringId);
}
