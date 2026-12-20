package com.immapa.management.service;

import com.immapa.management.dto.assessment.MemberAssessmentRequest;
import com.immapa.management.dto.assessment.MemberAssessmentResponse;
import com.immapa.management.dto.assessment.MemberAssessmentWeightsDto;
import com.immapa.management.dto.common.PagedResponse;
import com.immapa.management.entity.CabinetPeriod;
import com.immapa.management.entity.Member;
import com.immapa.management.entity.MemberEvaluation;
import com.immapa.management.entity.OrganizationSetting;
import com.immapa.management.entity.User;
import com.immapa.management.entity.WorkProgram;
import com.immapa.management.enums.AccessAuditAction;
import com.immapa.management.enums.AwardQuarter;
import com.immapa.management.exception.BusinessValidationException;
import com.immapa.management.exception.ConflictException;
import com.immapa.management.exception.ResourceNotFoundException;
import com.immapa.management.repository.CabinetPeriodRepository;
import com.immapa.management.repository.MemberEvaluationRepository;
import com.immapa.management.repository.MemberRepository;
import com.immapa.management.repository.OrganizationSettingRepository;
import com.immapa.management.repository.UserRepository;
import com.immapa.management.repository.WorkProgramRepository;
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
public class MemberAssessmentService {

    private static final String KEY_WEIGHT_ATTENDANCE = "member_assessment.weight.attendance";
    private static final String KEY_WEIGHT_PARTICIPATION = "member_assessment.weight.participation";
    private static final String KEY_WEIGHT_RESPONSIBILITY = "member_assessment.weight.responsibility";
    private static final String KEY_WEIGHT_CONTRIBUTION = "member_assessment.weight.contribution";

    private static final BigDecimal DEFAULT_ATTENDANCE_WEIGHT = new BigDecimal("20.00");
    private static final BigDecimal DEFAULT_PARTICIPATION_WEIGHT = new BigDecimal("25.00");
    private static final BigDecimal DEFAULT_RESPONSIBILITY_WEIGHT = new BigDecimal("25.00");
    private static final BigDecimal DEFAULT_CONTRIBUTION_WEIGHT = new BigDecimal("30.00");
    private static final BigDecimal HUNDRED = new BigDecimal("100.00");

    private final MemberEvaluationRepository memberEvaluationRepository;
    private final CabinetPeriodRepository cabinetPeriodRepository;
    private final MemberRepository memberRepository;
    private final WorkProgramRepository workProgramRepository;
    private final OrganizationSettingRepository organizationSettingRepository;
    private final UserRepository userRepository;
    private final PeriodAccessAuthorizationService periodAccess;
    private final AuditLogService auditLogService;

    @Transactional(readOnly = true)
    public MemberAssessmentWeightsDto getWeights() {
        return MemberAssessmentWeightsDto.builder()
                .attendanceWeight(readWeight(KEY_WEIGHT_ATTENDANCE, DEFAULT_ATTENDANCE_WEIGHT))
                .participationWeight(readWeight(KEY_WEIGHT_PARTICIPATION, DEFAULT_PARTICIPATION_WEIGHT))
                .responsibilityWeight(readWeight(KEY_WEIGHT_RESPONSIBILITY, DEFAULT_RESPONSIBILITY_WEIGHT))
                .contributionWeight(readWeight(KEY_WEIGHT_CONTRIBUTION, DEFAULT_CONTRIBUTION_WEIGHT))
                .build();
    }

    @Transactional
    public MemberAssessmentWeightsDto updateWeights(MemberAssessmentWeightsDto dto, UserPrincipal principal) {
        periodAccess.requireSekjen(principal);

        BigDecimal total = dto.getAttendanceWeight()
                .add(dto.getParticipationWeight())
                .add(dto.getResponsibilityWeight())
                .add(dto.getContributionWeight());

        if (total.compareTo(HUNDRED) != 0) {
            throw new BusinessValidationException("Total bobot penilaian anggota harus tepat 100.00%. Saat ini: " + total + "%.");
        }

        User actor = userRepository.findById(principal.getId()).orElse(null);
        saveSetting(KEY_WEIGHT_ATTENDANCE, dto.getAttendanceWeight(), "Bobot kehadiran penilaian anggota (%)", actor);
        saveSetting(KEY_WEIGHT_PARTICIPATION, dto.getParticipationWeight(), "Bobot partisipasi penilaian anggota (%)", actor);
        saveSetting(KEY_WEIGHT_RESPONSIBILITY, dto.getResponsibilityWeight(), "Bobot tanggung jawab penilaian anggota (%)", actor);
        saveSetting(KEY_WEIGHT_CONTRIBUTION, dto.getContributionWeight(), "Bobot kontribusi penilaian anggota (%)", actor);

        return getWeights();
    }

    @Transactional(readOnly = true)
    public PagedResponse<MemberAssessmentResponse> getAll(
            Long cabinetPeriodId,
            Long divisionId,
            Long memberId,
            AwardQuarter quarter,
            String search,
            Pageable pageable,
            UserPrincipal principal
    ) {
        List<Long> readablePeriodIds = periodAccess.resolveReadablePeriodIds(cabinetPeriodId, principal);
        if (readablePeriodIds.isEmpty()) {
            return PagedResponse.from(Page.empty(pageable));
        }

        MemberAssessmentWeightsDto weights = getWeights();

        Specification<MemberEvaluation> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(root.get("cabinetPeriod").get("id").in(readablePeriodIds));

            if (divisionId != null) {
                predicates.add(cb.equal(root.get("member").get("division").get("id"), divisionId));
            }
            if (memberId != null) {
                predicates.add(cb.equal(root.get("member").get("id"), memberId));
            }
            if (quarter != null) {
                predicates.add(cb.equal(root.get("quarter"), quarter));
            }
            if (StringUtils.hasText(search)) {
                String pattern = "%" + search.trim().toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("member").get("fullName")), pattern),
                        cb.like(cb.lower(root.get("member").get("nim")), pattern),
                        cb.like(cb.lower(root.get("workProgram").get("name")), pattern)
                ));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        Page<MemberAssessmentResponse> page = memberEvaluationRepository.findAll(spec, pageable)
                .map(eval -> toResponse(eval, weights));
        return PagedResponse.from(page);
    }

    @Transactional(readOnly = true)
    public MemberAssessmentResponse getById(Long id, UserPrincipal principal) {
        MemberEvaluation eval = memberEvaluationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Penilaian anggota tidak ditemukan."));
        periodAccess.requireReadPeriod(eval.getCabinetPeriod().getId(), principal);
        return toResponse(eval, getWeights());
    }

    @Transactional
    public MemberAssessmentResponse create(MemberAssessmentRequest request, UserPrincipal principal) {
        periodAccess.requireWritePeriod(request.getCabinetPeriodId(), principal);

        CabinetPeriod period = cabinetPeriodRepository.findById(request.getCabinetPeriodId())
                .orElseThrow(() -> new ResourceNotFoundException("Periode kabinet tidak ditemukan."));

        Member member = memberRepository.findById(request.getMemberId())
                .orElseThrow(() -> new ResourceNotFoundException("Anggota tidak ditemukan."));
        validateSamePeriod(period.getId(), member.getCabinetPeriod().getId(), "Anggota");

        WorkProgram workProgram = workProgramRepository.findById(request.getWorkProgramId())
                .orElseThrow(() -> new ResourceNotFoundException("Program kerja tidak ditemukan."));
        validateSamePeriod(period.getId(), workProgram.getCabinetPeriod().getId(), "Program kerja");

        if (memberEvaluationRepository.existsByMemberIdAndWorkProgramId(member.getId(), workProgram.getId())) {
            throw new ConflictException("Penilaian untuk anggota dan program kerja ini sudah ada.");
        }

        MemberAssessmentWeightsDto weights = getWeights();
        BigDecimal finalScore = calculateFinalScore(request, weights);
        User evaluator = userRepository.findById(principal.getId()).orElse(null);

        MemberEvaluation eval = MemberEvaluation.builder()
                .cabinetPeriod(period)
                .member(member)
                .workProgram(workProgram)
                .attendanceScore(request.getAttendanceScore())
                .participationScore(request.getParticipationScore())
                .responsibilityScore(request.getResponsibilityScore())
                .contributionScore(request.getContributionScore())
                .finalScore(finalScore)
                .evaluatorNote(request.getEvaluatorNote())
                .quarter(request.getQuarter())
                .evaluatedBy(evaluator)
                .build();

        MemberEvaluation saved = memberEvaluationRepository.save(eval);
        auditLogService.log(
                period,
                AccessAuditAction.CREATE,
                principal,
                "MEMBER_ASSESSMENT:" + saved.getId(),
                "Menilai anggota '" + member.getFullName() + "' pada proker '" + workProgram.getName() + "' (skor akhir: " + finalScore + ")."
        );
        return toResponse(saved, weights);
    }

    @Transactional
    public MemberAssessmentResponse update(Long id, MemberAssessmentRequest request, UserPrincipal principal) {
        MemberEvaluation eval = memberEvaluationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Penilaian anggota tidak ditemukan."));

        periodAccess.requireWritePeriod(eval.getCabinetPeriod().getId(), principal);
        if (!eval.getCabinetPeriod().getId().equals(request.getCabinetPeriodId())) {
            periodAccess.requireWritePeriod(request.getCabinetPeriodId(), principal);
        }

        CabinetPeriod targetPeriod = cabinetPeriodRepository.findById(request.getCabinetPeriodId())
                .orElseThrow(() -> new ResourceNotFoundException("Periode kabinet tidak ditemukan."));

        Member member = memberRepository.findById(request.getMemberId())
                .orElseThrow(() -> new ResourceNotFoundException("Anggota tidak ditemukan."));
        validateSamePeriod(targetPeriod.getId(), member.getCabinetPeriod().getId(), "Anggota");

        WorkProgram workProgram = workProgramRepository.findById(request.getWorkProgramId())
                .orElseThrow(() -> new ResourceNotFoundException("Program kerja tidak ditemukan."));
        validateSamePeriod(targetPeriod.getId(), workProgram.getCabinetPeriod().getId(), "Program kerja");

        if (memberEvaluationRepository.existsByMemberIdAndWorkProgramIdAndIdNot(member.getId(), workProgram.getId(), id)) {
            throw new ConflictException("Penilaian untuk anggota dan program kerja ini sudah ada.");
        }

        MemberAssessmentWeightsDto weights = getWeights();
        BigDecimal finalScore = calculateFinalScore(request, weights);
        User evaluator = userRepository.findById(principal.getId()).orElse(null);

        eval.setCabinetPeriod(targetPeriod);
        eval.setMember(member);
        eval.setWorkProgram(workProgram);
        eval.setAttendanceScore(request.getAttendanceScore());
        eval.setParticipationScore(request.getParticipationScore());
        eval.setResponsibilityScore(request.getResponsibilityScore());
        eval.setContributionScore(request.getContributionScore());
        eval.setFinalScore(finalScore);
        eval.setEvaluatorNote(request.getEvaluatorNote());
        eval.setQuarter(request.getQuarter());
        eval.setEvaluatedBy(evaluator);

        MemberEvaluation saved = memberEvaluationRepository.save(eval);
        auditLogService.log(
                targetPeriod,
                AccessAuditAction.UPDATE,
                principal,
                "MEMBER_ASSESSMENT:" + saved.getId(),
                "Memperbarui penilaian anggota '" + member.getFullName() + "' pada proker '" + workProgram.getName() + "' (skor akhir: " + finalScore + ")."
        );
        return toResponse(saved, weights);
    }

    private BigDecimal calculateFinalScore(MemberAssessmentRequest req, MemberAssessmentWeightsDto weights) {
        BigDecimal weightedSum = BigDecimal.valueOf(req.getAttendanceScore()).multiply(weights.getAttendanceWeight())
                .add(BigDecimal.valueOf(req.getParticipationScore()).multiply(weights.getParticipationWeight()))
                .add(BigDecimal.valueOf(req.getResponsibilityScore()).multiply(weights.getResponsibilityWeight()))
                .add(BigDecimal.valueOf(req.getContributionScore()).multiply(weights.getContributionWeight()));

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

    private void validateSamePeriod(Long expectedPeriodId, Long actualPeriodId, String label) {
        if (!expectedPeriodId.equals(actualPeriodId)) {
            throw new BusinessValidationException(label + " tidak berada pada periode kabinet yang sama.");
        }
    }

    private MemberAssessmentResponse toResponse(MemberEvaluation eval, MemberAssessmentWeightsDto weights) {
        BigDecimal contributionAvg = BigDecimal.valueOf(
                        eval.getParticipationScore() + eval.getResponsibilityScore() + eval.getContributionScore()
                )
                .divide(BigDecimal.valueOf(3), 2, RoundingMode.HALF_UP);

        User evaluator = eval.getEvaluatedBy();
        return MemberAssessmentResponse.builder()
                .id(eval.getId())
                .cabinetPeriodId(eval.getCabinetPeriod().getId())
                .cabinetPeriodName(eval.getCabinetPeriod().getName())
                .memberId(eval.getMember().getId())
                .memberName(eval.getMember().getFullName())
                .memberNim(eval.getMember().getNim())
                .divisionId(eval.getMember().getDivision().getId())
                .divisionName(eval.getMember().getDivision().getName())
                .workProgramId(eval.getWorkProgram().getId())
                .workProgramName(eval.getWorkProgram().getName())
                .attendanceScore(eval.getAttendanceScore())
                .participationScore(eval.getParticipationScore())
                .responsibilityScore(eval.getResponsibilityScore())
                .contributionScore(eval.getContributionScore())
                .contributionAverageScore(contributionAvg)
                .weightsUsed(weights)
                .finalScore(eval.getFinalScore())
                .evaluatorNote(eval.getEvaluatorNote())
                .quarter(eval.getQuarter())
                .evaluatedByUserId(evaluator != null ? evaluator.getId() : null)
                .evaluatedByName(evaluator != null ? evaluator.getFullName() : null)
                .evaluatedAt(eval.getEvaluatedAt())
                .build();
    }
}
