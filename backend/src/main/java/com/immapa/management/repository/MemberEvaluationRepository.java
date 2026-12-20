package com.immapa.management.repository;

import com.immapa.management.entity.MemberEvaluation;
import com.immapa.management.enums.AwardQuarter;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;

public interface MemberEvaluationRepository extends JpaRepository<MemberEvaluation, Long>, JpaSpecificationExecutor<MemberEvaluation> {
    List<MemberEvaluation> findByCabinetPeriodId(Long cabinetPeriodId);
    List<MemberEvaluation> findByMemberId(Long memberId);
    List<MemberEvaluation> findByWorkProgramId(Long workProgramId);
    List<MemberEvaluation> findByCabinetPeriodIdAndQuarter(Long cabinetPeriodId, AwardQuarter quarter);
    List<MemberEvaluation> findByCabinetPeriodIdAndMemberDivisionIdAndQuarter(Long cabinetPeriodId, Long divisionId, AwardQuarter quarter);
    boolean existsByMemberIdAndWorkProgramId(Long memberId, Long workProgramId);
    boolean existsByMemberIdAndWorkProgramIdAndIdNot(Long memberId, Long workProgramId, Long id);
}
