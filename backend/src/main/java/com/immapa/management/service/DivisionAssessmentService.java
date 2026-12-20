package com.immapa.management.service;

import com.immapa.management.dto.assessment.DivisionAssessmentRequest;
import com.immapa.management.dto.assessment.DivisionAssessmentResponse;
import com.immapa.management.dto.assessment.DivisionAssessmentWeightsDto;
import com.immapa.management.dto.common.PagedResponse;
import com.immapa.management.entity.CabinetPeriod;
import com.immapa.management.entity.Division;
import com.immapa.management.entity.DivisionAssessment;
import com.immapa.management.entity.MemberEvaluation;
import com.immapa.management.entity.OrganizationSetting;
import com.immapa.management.entity.ProgramMonitoring;
import com.immapa.management.entity.User;
import com.immapa.management.enums.AccessAuditAction;
import com.immapa.management.enums.AwardQuarter;
import com.immapa.management.exception.BusinessValidationException;
import com.immapa.management.exception.ConflictException;
import com.immapa.management.exception.ResourceNotFoundException;
import com.immapa.management.repository.CabinetPeriodRepository;
import com.immapa.management.repository.DivisionAssessmentRepository;
import com.immapa.management.repository.DivisionRepository;
import com.immapa.management.repository.MemberEvaluationRepository;
import com.immapa.management.repository.OrganizationSettingRepository;
import com.immapa.management.repository.ProgramMonitoringRepository;
import com.immapa.management.repository.UserRepository;
import com.immapa.management.security.PeriodAccessAuthorizationService;
import com.immapa.management.security.UserPrincipal;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DivisionAssessmentService {

    private static final String KEY_WEIGHT_MONITORING = "division_assessment.weight.monitoring";
    private static final String KEY_WEIGHT_ATTENDANCE = "division_assessment.weight.attendance";
    private static final String KEY_WEIGHT_CONTRIBUTION = "division_assessment.weight.contribution";

    private static final BigDecimal DEFAULT_MONITORING_WEIGHT = new BigDecimal("50.00");
    private static final BigDecimal DEFAULT_ATTENDANCE_WEIGHT = new BigDecimal("20.00");
    private static final BigDecimal DEFAULT_CONTRIBUTION_WEIGHT = new BigDecimal("30.00");
    private static final BigDecimal HUNDRED = new BigDecimal("100.00");

    private final DivisionAssessmentRepository divisionAssessmentRepository;
    private final CabinetPeriodRepository cabinetPeriodRepository;
    private final DivisionRepository divisionRepository;
    private final ProgramMonitoringRepository programMonitoringRepository;
    private final MemberEvaluationRepository memberEvaluationRepository;
    private final OrganizationSettingRepository organizationSettingRepository;
    private final UserRepository userRepository;
    private final PeriodAccessAuthorizationService periodAccess;
    private final AuditLogService auditLogService;

    @Transactional(readOnly = true)
    public DivisionAssessmentWeightsDto getWeights() {
        return DivisionAssessmentWeightsDto.builder()
                .monitoringWeight(readWeight(KEY_WEIGHT_MONITORING, DEFAULT_MONITORING_WEIGHT))
                .attendanceWeight(readWeight(KEY_WEIGHT_ATTENDANCE, DEFAULT_ATTENDANCE_WEIGHT))
                .contributionWeight(readWeight(KEY_WEIGHT_CONTRIBUTION, DEFAULT_CONTRIBUTION_WEIGHT))
                .build();
    }

    @Transactional
    public DivisionAssessmentWeightsDto updateWeights(DivisionAssessmentWeightsDto dto, UserPrincipal principal) {
        periodAccess.requireSekjen(principal);

        BigDecimal total = dto.getMonitoringWeight()
                .add(dto.getAttendanceWeight())
                .add(dto.getContributionWeight());

        if (total.compareTo(HUNDRED) != 0) {
            throw new BusinessValidationException("Total bobot penilaian divisi harus tepat 100.00%. Saat ini: " + total + "%.");
        }

        User actor = userRepository.findById(principal.getId()).orElse(null);
        saveSetting(KEY_WEIGHT_MONITORING, dto.getMonitoringWeight(), "Bobot monitoring program kerja penilaian divisi (%)", actor);
        saveSetting(KEY_WEIGHT_ATTENDANCE, dto.getAttendanceWeight(), "Bobot kehadiran anggota penilaian divisi (%)", actor);
        saveSetting(KEY_WEIGHT_CONTRIBUTION, dto.getContributionWeight(), "Bobot kontribusi anggota penilaian divisi (%)", actor);

        return getWeights();
    }

    @Transactional(readOnly = true)
    public PagedResponse<DivisionAssessmentResponse> getAll(
            Long cabinetPeriodId,
            Long divisionId,
            AwardQuarter quarter,
            String search,
            Pageable pageable,
            UserPrincipal principal
    ) {
        List<Long> readablePeriodIds = periodAccess.resolveReadablePeriodIds(cabinetPeriodId, principal);
        if (readablePeriodIds.isEmpty()) {
            return PagedResponse.from(Page.empty(pageable));
        }

        Specification<DivisionAssessment> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(root.get("cabinetPeriod").get("id").in(readablePeriodIds));

            if (divisionId != null) {
                predicates.add(cb.equal(root.get("division").get("id"), divisionId));
            }
            if (quarter != null) {
                predicates.add(cb.equal(root.get("quarter"), quarter));
            }
            if (StringUtils.hasText(search)) {
                String pattern = "%" + search.trim().toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("division").get("name")), pattern),
                        cb.like(cb.lower(root.get("division").get("headName")), pattern)
                ));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        Page<DivisionAssessmentResponse> page = divisionAssessmentRepository.findAll(spec, pageable)
                .map(this::toResponse);
        return PagedResponse.from(page);
    }

    @Transactional(readOnly = true)
    public DivisionAssessmentResponse getById(Long id, UserPrincipal principal) {
        DivisionAssessment assessment = divisionAssessmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Penilaian divisi tidak ditemukan."));
        periodAccess.requireReadPeriod(assessment.getCabinetPeriod().getId(), principal);
        return toResponse(assessment);
    }

    @Transactional
    public DivisionAssessmentResponse create(DivisionAssessmentRequest request, UserPrincipal principal) {
        periodAccess.requireWritePeriod(request.getCabinetPeriodId(), principal);

        CabinetPeriod period = cabinetPeriodRepository.findById(request.getCabinetPeriodId())
                .orElseThrow(() -> new ResourceNotFoundException("Periode kabinet tidak ditemukan."));

        Division division = divisionRepository.findById(request.getDivisionId())
                .orElseThrow(() -> new ResourceNotFoundException("Divisi tidak ditemukan."));

        if (!division.getCabinetPeriod().getId().equals(period.getId())) {
            throw new BusinessValidationException("Divisi tidak berada pada periode kabinet yang sama.");
        }

        if (divisionAssessmentRepository.existsByCabinetPeriodIdAndDivisionIdAndQuarter(
                period.getId(), division.getId(), request.getQuarter())) {
            throw new ConflictException("Penilaian divisi untuk kuartal ini sudah ada.");
        }

        DivisionAssessmentWeightsDto weights = getWeights();
        BigDecimal monitoringAvg = resolveMonitoringAvg(request, period.getId(), division.getId());
        BigDecimal attendanceAvg = resolveAttendanceAvg(request, period.getId(), division.getId(), request.getQuarter());
        BigDecimal contributionAvg = resolveContributionAvg(request, period.getId(), division.getId(), request.getQuarter());
        BigDecimal finalScore = calculateFinalScore(monitoringAvg, attendanceAvg, contributionAvg, weights);

        User evaluator = userRepository.findById(principal.getId()).orElse(null);

        DivisionAssessment assessment = DivisionAssessment.builder()
                .cabinetPeriod(period)
                .division(division)
                .quarter(request.getQuarter())
                .programMonitoringAvg(monitoringAvg)
                .memberAttendanceAvg(attendanceAvg)
                .memberContributionAvg(contributionAvg)
                .monitoringWeight(weights.getMonitoringWeight())
                .attendanceWeight(weights.getAttendanceWeight())
                .contributionWeight(weights.getContributionWeight())
                .finalScore(finalScore)
                .evaluatorNote(request.getEvaluatorNote())
                .evaluatedBy(evaluator)
                .build();

        DivisionAssessment saved = divisionAssessmentRepository.save(assessment);
        auditLogService.log(
                period,
                AccessAuditAction.CREATE,
                principal,
                "DIVISION_ASSESSMENT:" + saved.getId(),
                "Membuat penilaian divisi '" + division.getName() + "' (" + saved.getQuarter() + ") dengan skor akhir " + finalScore + "."
        );
        return toResponse(saved);
    }

    @Transactional
    public DivisionAssessmentResponse update(Long id, DivisionAssessmentRequest request, UserPrincipal principal) {
        DivisionAssessment assessment = divisionAssessmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Penilaian divisi tidak ditemukan."));

        periodAccess.requireWritePeriod(assessment.getCabinetPeriod().getId(), principal);
        if (!assessment.getCabinetPeriod().getId().equals(request.getCabinetPeriodId())) {
            periodAccess.requireWritePeriod(request.getCabinetPeriodId(), principal);
        }

        CabinetPeriod targetPeriod = cabinetPeriodRepository.findById(request.getCabinetPeriodId())
                .orElseThrow(() -> new ResourceNotFoundException("Periode kabinet tidak ditemukan."));

        Division division = divisionRepository.findById(request.getDivisionId())
                .orElseThrow(() -> new ResourceNotFoundException("Divisi tidak ditemukan."));

        if (!division.getCabinetPeriod().getId().equals(targetPeriod.getId())) {
            throw new BusinessValidationException("Divisi tidak berada pada periode kabinet yang sama.");
        }

        if (divisionAssessmentRepository.existsByCabinetPeriodIdAndDivisionIdAndQuarterAndIdNot(
                targetPeriod.getId(), division.getId(), request.getQuarter(), id)) {
            throw new ConflictException("Penilaian divisi untuk kuartal ini sudah ada.");
        }

        DivisionAssessmentWeightsDto weights = getWeights();
        BigDecimal monitoringAvg = resolveMonitoringAvg(request, targetPeriod.getId(), division.getId());
        BigDecimal attendanceAvg = resolveAttendanceAvg(request, targetPeriod.getId(), division.getId(), request.getQuarter());
        BigDecimal contributionAvg = resolveContributionAvg(request, targetPeriod.getId(), division.getId(), request.getQuarter());
        BigDecimal finalScore = calculateFinalScore(monitoringAvg, attendanceAvg, contributionAvg, weights);

        User evaluator = userRepository.findById(principal.getId()).orElse(null);

        assessment.setCabinetPeriod(targetPeriod);
        assessment.setDivision(division);
        assessment.setQuarter(request.getQuarter());
        assessment.setProgramMonitoringAvg(monitoringAvg);
        assessment.setMemberAttendanceAvg(attendanceAvg);
        assessment.setMemberContributionAvg(contributionAvg);
        assessment.setMonitoringWeight(weights.getMonitoringWeight());
        assessment.setAttendanceWeight(weights.getAttendanceWeight());
        assessment.setContributionWeight(weights.getContributionWeight());
        assessment.setFinalScore(finalScore);
        assessment.setEvaluatorNote(request.getEvaluatorNote());
        assessment.setEvaluatedBy(evaluator);

        DivisionAssessment saved = divisionAssessmentRepository.save(assessment);
        auditLogService.log(
                targetPeriod,
                AccessAuditAction.UPDATE,
                principal,
                "DIVISION_ASSESSMENT:" + saved.getId(),
                "Memperbarui penilaian divisi '" + division.getName() + "' (" + saved.getQuarter() + ") dengan skor akhir " + finalScore + "."
        );
        return toResponse(saved);
    }

    private BigDecimal resolveMonitoringAvg(DivisionAssessmentRequest request, Long periodId, Long divisionId) {
        if (request.getProgramMonitoringAvg() != null) {
            return request.getProgramMonitoringAvg().setScale(2, RoundingMode.HALF_UP);
        }
        List<ProgramMonitoring> monitorings = programMonitoringRepository
                .findByWorkProgramCabinetPeriodIdAndDivisionId(periodId, divisionId);
        if (monitorings.isEmpty()) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        double avg = monitorings.stream()
                .mapToInt(ProgramMonitoring::getTotalScore)
                .average()
                .orElse(0.0);
        return BigDecimal.valueOf(avg).setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal resolveAttendanceAvg(DivisionAssessmentRequest request, Long periodId, Long divisionId, AwardQuarter quarter) {
        if (request.getMemberAttendanceAvg() != null) {
            return request.getMemberAttendanceAvg().setScale(2, RoundingMode.HALF_UP);
        }
        List<MemberEvaluation> evaluations = memberEvaluationRepository
                .findByCabinetPeriodIdAndMemberDivisionIdAndQuarter(periodId, divisionId, quarter);
        if (evaluations.isEmpty()) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        double avg = evaluations.stream()
                .mapToInt(MemberEvaluation::getAttendanceScore)
                .average()
                .orElse(0.0);
        return BigDecimal.valueOf(avg).setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal resolveContributionAvg(DivisionAssessmentRequest request, Long periodId, Long divisionId, AwardQuarter quarter) {
        if (request.getMemberContributionAvg() != null) {
            return request.getMemberContributionAvg().setScale(2, RoundingMode.HALF_UP);
        }
        List<MemberEvaluation> evaluations = memberEvaluationRepository
                .findByCabinetPeriodIdAndMemberDivisionIdAndQuarter(periodId, divisionId, quarter);
        if (evaluations.isEmpty()) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        double avg = evaluations.stream()
                .mapToDouble(e -> (e.getParticipationScore() + e.getResponsibilityScore() + e.getContributionScore()) / 3.0)
                .average()
                .orElse(0.0);
        return BigDecimal.valueOf(avg).setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal calculateFinalScore(
            BigDecimal monitoringAvg,
            BigDecimal attendanceAvg,
            BigDecimal contributionAvg,
            DivisionAssessmentWeightsDto weights
    ) {
        BigDecimal weightedSum = monitoringAvg.multiply(weights.getMonitoringWeight())
                .add(attendanceAvg.multiply(weights.getAttendanceWeight()))
                .add(contributionAvg.multiply(weights.getContributionWeight()));
        return weightedSum.divide(HUNDRED, 2, RoundingMode.HALF_UP);
    }

    private BigDecimal readWeight(String key, BigDecimal defaultValue) {
        return organizationSettingRepository.findBySettingKey(key)
                .map(setting -> {
                    try {
                        return new BigDecimal(setting.getSettingValue()).setScale(2, RoundingMode.HALF_UP);
                    } catch (NumberFormatException ex) {
                        return defaultValue;
                    }
                })
                .orElse(defaultValue);
    }

    private void saveSetting(String key, BigDecimal value, String description, User actor) {
        OrganizationSetting setting = organizationSettingRepository.findBySettingKey(key)
                .orElseGet(() -> OrganizationSetting.builder()
                        .settingKey(key)
                        .description(description)
                        .build());
        setting.setSettingValue(value.setScale(2, RoundingMode.HALF_UP).toPlainString());
        setting.setUpdatedBy(actor);
        organizationSettingRepository.save(setting);
    }

    private DivisionAssessmentResponse toResponse(DivisionAssessment da) {
        User evaluator = da.getEvaluatedBy();
        return DivisionAssessmentResponse.builder()
                .id(da.getId())
                .cabinetPeriodId(da.getCabinetPeriod().getId())
                .cabinetPeriodName(da.getCabinetPeriod().getName())
                .divisionId(da.getDivision().getId())
                .divisionName(da.getDivision().getName())
                .quarter(da.getQuarter())
                .programMonitoringAvg(da.getProgramMonitoringAvg())
                .memberAttendanceAvg(da.getMemberAttendanceAvg())
                .memberContributionAvg(da.getMemberContributionAvg())
                .weightsUsed(DivisionAssessmentWeightsDto.builder()
                        .monitoringWeight(da.getMonitoringWeight())
                        .attendanceWeight(da.getAttendanceWeight())
                        .contributionWeight(da.getContributionWeight())
                        .build())
                .finalScore(da.getFinalScore())
                .evaluatorNote(da.getEvaluatorNote())
                .evaluatedByUserId(evaluator != null ? evaluator.getId() : null)
                .evaluatedByName(evaluator != null ? evaluator.getFullName() : null)
                .evaluatedAt(da.getEvaluatedAt())
                .updatedAt(da.getUpdatedAt())
                .build();
    }
}
