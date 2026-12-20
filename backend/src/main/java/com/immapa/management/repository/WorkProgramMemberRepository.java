package com.immapa.management.repository;

import com.immapa.management.entity.WorkProgramMember;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface WorkProgramMemberRepository extends JpaRepository<WorkProgramMember, Long> {
    List<WorkProgramMember> findByWorkProgramId(Long workProgramId);
    List<WorkProgramMember> findByMemberId(Long memberId);
    Optional<WorkProgramMember> findByWorkProgramIdAndMemberId(Long workProgramId, Long memberId);
    boolean existsByWorkProgramIdAndMemberId(Long workProgramId, Long memberId);
}
