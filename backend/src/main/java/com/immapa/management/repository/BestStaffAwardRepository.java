package com.immapa.management.repository;

import com.immapa.management.entity.BestStaffAward;
import com.immapa.management.enums.AwardQuarter;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BestStaffAwardRepository extends JpaRepository<BestStaffAward, Long> {
    List<BestStaffAward> findByCabinetPeriodIdAndQuarterOrderByRankPositionAsc(Long cabinetPeriodId, AwardQuarter quarter);
    List<BestStaffAward> findByCabinetPeriodIdOrderByQuarterAscRankPositionAsc(Long cabinetPeriodId);
}
