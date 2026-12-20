package com.immapa.management.service;

import com.immapa.management.dto.report.*;
import com.immapa.management.entity.Aspiration;
import com.immapa.management.entity.CabinetPeriod;
import com.immapa.management.entity.Division;
import com.immapa.management.entity.DivisionAssessment;
import com.immapa.management.entity.Member;
import com.immapa.management.entity.MemberEvaluation;
import com.immapa.management.entity.ProgramMonitoring;
import com.immapa.management.entity.WorkProgram;
import com.immapa.management.enums.AspirationCategory;
import com.immapa.management.enums.AspirationStatus;
import com.immapa.management.enums.MemberStatus;
import com.immapa.management.enums.MonitoringCategory;
import com.immapa.management.enums.WorkProgramStatus;
import com.immapa.management.exception.ResourceNotFoundException;
import com.immapa.management.repository.*;
import com.immapa.management.security.PeriodAccessAuthorizationService;
import com.immapa.management.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ReportService {

    private final CabinetPeriodRepository cabinetPeriodRepository;
    private final DivisionRepository divisionRepository;
    private final MemberRepository memberRepository;
    private final WorkProgramRepository workProgramRepository;
    private final ProgramMonitoringRepository programMonitoringRepository;
    private final MemberEvaluationRepository memberEvaluationRepository;
    private final DivisionAssessmentRepository divisionAssessmentRepository;
    private final AspirationRepository aspirationRepository;
    private final PeriodAccessAuthorizationService periodAccess;

    @Transactional(readOnly = true)
    public DashboardReportResponse getDashboardReport(Long cabinetPeriodId, UserPrincipal principal) {
        CabinetPeriod period = resolveAndAuthorizePeriod(cabinetPeriodId, principal);
        Long periodId = period.getId();

        List<Division> divisions = divisionRepository.findByCabinetPeriodId(periodId);
        List<Member> members = memberRepository.findByCabinetPeriodId(periodId);
        long activeMembers = members.stream().filter(m -> m.getStatus() == MemberStatus.AKTIF).count();

        List<WorkProgram> workPrograms = workProgramRepository.findByCabinetPeriodIdOrderByScheduledDateAsc(periodId);
        Map<String, Long> wpByStatus = new LinkedHashMap<>();
        for (WorkProgramStatus st : WorkProgramStatus.values()) {
            wpByStatus.put(st.name(), workPrograms.stream().filter(wp -> wp.getStatus() == st).count());
        }

        List<ProgramMonitoring> monitorings = programMonitoringRepository.findByWorkProgramCabinetPeriodIdOrderByMonitoringDateDesc(periodId);
        BigDecimal avgMonitoring = averageInt(monitorings.stream().map(ProgramMonitoring::getTotalScore).toList());
        Map<String, Long> monByCat = new LinkedHashMap<>();
        for (MonitoringCategory cat : MonitoringCategory.values()) {
            monByCat.put(cat.name(), monitorings.stream().filter(m -> m.getCategory() == cat).count());
        }

        List<Aspiration> aspirations = aspirationRepository.findByCabinetPeriodIdOrderBySubmittedAtDesc(periodId);
        Map<String, Long> aspByStatus = new LinkedHashMap<>();
        for (AspirationStatus st : AspirationStatus.values()) {
            aspByStatus.put(st.name(), aspirations.stream().filter(a -> a.getStatus() == st).count());
        }

        return DashboardReportResponse.builder()
                .cabinetPeriodId(periodId)
                .cabinetPeriodName(period.getName())
                .totalDivisions(divisions.size())
                .activeMembers(activeMembers)
                .totalMembers(members.size())
                .totalWorkPrograms(workPrograms.size())
                .workProgramsByStatus(wpByStatus)
                .totalMonitorings(monitorings.size())
                .averageMonitoringScore(avgMonitoring)
                .monitoringByCategory(monByCat)
                .totalAspirations(aspirations.size())
                .aspirationsByStatus(aspByStatus)
                .build();
    }

    @Transactional(readOnly = true)
    public MonitoringSummaryReportResponse getMonitoringReport(Long cabinetPeriodId, UserPrincipal principal) {
        CabinetPeriod period = resolveAndAuthorizePeriod(cabinetPeriodId, principal);
        Long periodId = period.getId();

        List<ProgramMonitoring> monitorings = programMonitoringRepository.findByWorkProgramCabinetPeriodIdOrderByMonitoringDateDesc(periodId);
        Map<String, Long> countByCategory = new LinkedHashMap<>();
        for (MonitoringCategory cat : MonitoringCategory.values()) {
            countByCategory.put(cat.name(), monitorings.stream().filter(m -> m.getCategory() == cat).count());
        }

        List<Division> divisions = divisionRepository.findByCabinetPeriodId(periodId);
        List<MonitoringSummaryReportResponse.DivisionMonitoringStat> divStats = divisions.stream()
                .map(div -> {
                    List<ProgramMonitoring> divMon = monitorings.stream()
                            .filter(m -> m.getDivision().getId().equals(div.getId()))
                            .toList();
                    return MonitoringSummaryReportResponse.DivisionMonitoringStat.builder()
                            .divisionId(div.getId())
                            .divisionName(div.getName())
                            .reportCount(divMon.size())
                            .averageScore(averageInt(divMon.stream().map(ProgramMonitoring::getTotalScore).toList()))
                            .build();
                })
                .toList();

        return MonitoringSummaryReportResponse.builder()
                .cabinetPeriodId(periodId)
                .cabinetPeriodName(period.getName())
                .totalReports(monitorings.size())
                .overallAverageScore(averageInt(monitorings.stream().map(ProgramMonitoring::getTotalScore).toList()))
                .countByCategory(countByCategory)
                .divisionStats(divStats)
                .build();
    }

    @Transactional(readOnly = true)
    public MemberSummaryReportResponse getMembersReport(Long cabinetPeriodId, UserPrincipal principal) {
        CabinetPeriod period = resolveAndAuthorizePeriod(cabinetPeriodId, principal);
        Long periodId = period.getId();

        List<Member> members = memberRepository.findByCabinetPeriodId(periodId);
        Map<String, Long> countByStatus = new LinkedHashMap<>();
        for (MemberStatus st : MemberStatus.values()) {
            countByStatus.put(st.name(), members.stream().filter(m -> m.getStatus() == st).count());
        }

        List<Division> divisions = divisionRepository.findByCabinetPeriodId(periodId);
        List<MemberSummaryReportResponse.DivisionMemberStat> divStats = divisions.stream()
                .map(div -> {
                    List<Member> divMembers = members.stream()
                            .filter(m -> m.getDivision().getId().equals(div.getId()))
                            .toList();
                    long activeCount = divMembers.stream().filter(m -> m.getStatus() == MemberStatus.AKTIF).count();
                    return MemberSummaryReportResponse.DivisionMemberStat.builder()
                            .divisionId(div.getId())
                            .divisionName(div.getName())
                            .totalMembers(divMembers.size())
                            .activeMembers(activeCount)
                            .build();
                })
                .toList();

        List<MemberEvaluation> evaluations = memberEvaluationRepository.findByCabinetPeriodId(periodId);
        BigDecimal avgAttendance = averageInt(evaluations.stream().map(MemberEvaluation::getAttendanceScore).toList());
        BigDecimal avgFinal = averageBigDecimal(evaluations.stream().map(MemberEvaluation::getFinalScore).toList());

        return MemberSummaryReportResponse.builder()
                .cabinetPeriodId(periodId)
                .cabinetPeriodName(period.getName())
                .totalMembers(members.size())
                .countByStatus(countByStatus)
                .divisionStats(divStats)
                .averageAttendanceScore(avgAttendance)
                .averageFinalScore(avgFinal)
                .build();
    }

    @Transactional(readOnly = true)
    public DivisionSummaryReportResponse getDivisionsReport(Long cabinetPeriodId, UserPrincipal principal) {
        CabinetPeriod period = resolveAndAuthorizePeriod(cabinetPeriodId, principal);
        Long periodId = period.getId();

        List<Division> divisions = divisionRepository.findByCabinetPeriodId(periodId);
        List<DivisionSummaryReportResponse.DivisionDetailStat> details = divisions.stream()
                .map(div -> {
                    long activeMembers = memberRepository.countByDivisionIdAndStatus(div.getId(), MemberStatus.AKTIF);
                    long wpCount = workProgramRepository.findByDivisionId(div.getId()).size();
                    List<ProgramMonitoring> monitorings = programMonitoringRepository
                            .findByWorkProgramCabinetPeriodIdAndDivisionId(periodId, div.getId());
                    List<DivisionAssessment> assessments = divisionAssessmentRepository.findAll().stream()
                            .filter(da -> da.getCabinetPeriod().getId().equals(periodId)
                                    && da.getDivision().getId().equals(div.getId()))
                            .toList();

                    return DivisionSummaryReportResponse.DivisionDetailStat.builder()
                            .divisionId(div.getId())
                            .divisionName(div.getName())
                            .headName(div.getHeadName())
                            .activeMemberCount(activeMembers)
                            .workProgramCount(wpCount)
                            .monitoringCount(monitorings.size())
                            .averageMonitoringScore(averageInt(monitorings.stream().map(ProgramMonitoring::getTotalScore).toList()))
                            .averageAssessmentScore(averageBigDecimal(assessments.stream().map(DivisionAssessment::getFinalScore).toList()))
                            .build();
                })
                .toList();

        return DivisionSummaryReportResponse.builder()
                .cabinetPeriodId(periodId)
                .cabinetPeriodName(period.getName())
                .totalDivisions(divisions.size())
                .divisions(details)
                .build();
    }

    @Transactional(readOnly = true)
    public AspirationSummaryReportResponse getAspirationsReport(Long cabinetPeriodId, UserPrincipal principal) {
        CabinetPeriod period = resolveAndAuthorizePeriod(cabinetPeriodId, principal);
        Long periodId = period.getId();

        List<Aspiration> aspirations = aspirationRepository.findByCabinetPeriodIdOrderBySubmittedAtDesc(periodId);
        long anonymousCount = aspirations.stream().filter(a -> Boolean.TRUE.equals(a.getIsAnonymous())).count();

        Map<String, Long> countByStatus = new LinkedHashMap<>();
        for (AspirationStatus st : AspirationStatus.values()) {
            countByStatus.put(st.name(), aspirations.stream().filter(a -> a.getStatus() == st).count());
        }

        Map<String, Long> countByCategory = new LinkedHashMap<>();
        for (AspirationCategory cat : AspirationCategory.values()) {
            countByCategory.put(cat.name(), aspirations.stream().filter(a -> a.getCategory() == cat).count());
        }

        return AspirationSummaryReportResponse.builder()
                .cabinetPeriodId(periodId)
                .cabinetPeriodName(period.getName())
                .totalAspirations(aspirations.size())
                .anonymousCount(anonymousCount)
                .identifiedCount(aspirations.size() - anonymousCount)
                .countByStatus(countByStatus)
                .countByCategory(countByCategory)
                .build();
    }

    private CabinetPeriod resolveAndAuthorizePeriod(Long cabinetPeriodId, UserPrincipal principal) {
        CabinetPeriod period;
        if (cabinetPeriodId != null) {
            period = cabinetPeriodRepository.findById(cabinetPeriodId)
                    .orElseThrow(() -> new ResourceNotFoundException("Periode kabinet tidak ditemukan."));
        } else {
            period = cabinetPeriodRepository.findByIsActiveTrue()
                    .or(() -> cabinetPeriodRepository.findAllByOrderByStartYearDesc().stream().findFirst())
                    .orElseThrow(() -> new ResourceNotFoundException("Belum ada periode kabinet yang terdaftar."));
        }
        periodAccess.requireReadPeriod(period.getId(), principal);
        return period;
    }

    private BigDecimal averageInt(List<Integer> values) {
        if (values == null || values.isEmpty()) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        double avg = values.stream().mapToInt(Integer::intValue).average().orElse(0.0);
        return BigDecimal.valueOf(avg).setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal averageBigDecimal(List<BigDecimal> values) {
        if (values == null || values.isEmpty()) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        BigDecimal sum = values.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        return sum.divide(BigDecimal.valueOf(values.size()), 2, RoundingMode.HALF_UP);
    }
}
