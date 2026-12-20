package com.immapa.management.repository;

import com.immapa.management.entity.Award;
import com.immapa.management.enums.AwardQuarter;
import com.immapa.management.enums.AwardType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;

public interface AwardRepository extends JpaRepository<Award, Long>, JpaSpecificationExecutor<Award> {
    List<Award> findByCabinetPeriodIdAndAwardTypeOrderByRankPositionAsc(Long cabinetPeriodId, AwardType awardType);
    List<Award> findByCabinetPeriodIdAndAwardTypeAndQuarterOrderByRankPositionAsc(Long cabinetPeriodId, AwardType awardType, AwardQuarter quarter);
    boolean existsByCabinetPeriodIdAndAwardTypeAndQuarterAndRankPosition(Long cabinetPeriodId, AwardType awardType, AwardQuarter quarter, Integer rankPosition);
    boolean existsByCabinetPeriodIdAndAwardTypeAndRankPositionAndQuarterIsNull(Long cabinetPeriodId, AwardType awardType, Integer rankPosition);
}
