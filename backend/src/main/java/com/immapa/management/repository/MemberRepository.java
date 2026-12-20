package com.immapa.management.repository;

import com.immapa.management.entity.Member;
import com.immapa.management.enums.MemberStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;

public interface MemberRepository extends JpaRepository<Member, Long>, JpaSpecificationExecutor<Member> {
    List<Member> findByCabinetPeriodId(Long cabinetPeriodId);
    List<Member> findByCabinetPeriodIdAndDivisionId(Long cabinetPeriodId, Long divisionId);
    List<Member> findByCabinetPeriodIdAndStatus(Long cabinetPeriodId, MemberStatus status);
    Optional<Member> findByCabinetPeriodIdAndNim(Long cabinetPeriodId, String nim);
    boolean existsByCabinetPeriodIdAndNim(Long cabinetPeriodId, String nim);
    boolean existsByCabinetPeriodIdAndNimAndIdNot(Long cabinetPeriodId, String nim, Long id);
    long countByCabinetPeriodIdAndStatus(Long cabinetPeriodId, MemberStatus status);
    long countByDivisionIdAndStatus(Long divisionId, MemberStatus status);
}
