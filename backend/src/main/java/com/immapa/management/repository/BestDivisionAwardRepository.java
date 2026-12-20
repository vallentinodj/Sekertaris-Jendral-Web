package com.immapa.management.repository;

import com.immapa.management.entity.BestDivisionAward;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BestDivisionAwardRepository extends JpaRepository<BestDivisionAward, Long> {
    List<BestDivisionAward> findByCabinetPeriodIdOrderByRankPositionAsc(Long cabinetPeriodId);
}
