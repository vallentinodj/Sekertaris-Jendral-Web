package com.immapa.management.service;

import com.immapa.management.dto.award.AwardRankingItemResponse;
import com.immapa.management.dto.award.AwardRequest;
import com.immapa.management.dto.award.AwardResponse;
import com.immapa.management.dto.common.PagedResponse;
import com.immapa.management.entity.Award;
import com.immapa.management.entity.CabinetPeriod;
import com.immapa.management.entity.Division;
import com.immapa.management.entity.DivisionAssessment;
import com.immapa.management.entity.Member;
import com.immapa.management.entity.MemberEvaluation;
import com.immapa.management.entity.ProgramMonitoring;
import com.immapa.management.entity.User;
import com.immapa.management.enums.AccessAuditAction;
import com.immapa.management.enums.AwardQuarter;
import com.immapa.management.enums.AwardType;
import com.immapa.management.exception.BusinessValidationException;
import com.immapa.management.exception.ConflictException;
import com.immapa.management.exception.ResourceNotFoundException;
import com.immapa.management.repository.AwardRepository;
import com.immapa.management.repository.CabinetPeriodRepository;
import com.immapa.management.repository.DivisionAssessmentRepository;
import com.immapa.management.repository.DivisionRepository;
import com.immapa.management.repository.MemberEvaluationRepository;
import com.immapa.management.repository.MemberRepository;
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

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AwardService {

    private final AwardRepository awardRepository;
    private final CabinetPeriodRepository cabinetPeriodRepository;
    private final MemberRepository memberRepository;
    private final DivisionRepository divisionRepository;
    private final MemberEvaluationRepository memberEvaluationRepository;
    private final DivisionAssessmentRepository divisionAssessmentRepository;
    private final ProgramMonitoringRepository programMonitoringRepository;
    private final UserRepository userRepository;
    private final PeriodAccessAuthorizationService periodAccess;
    private final AuditLogService auditLogService;

    @Transactional(readOnly = true)
    public PagedResponse<AwardResponse> getAll(
            Long cabinetPeriodId,
            AwardType awardType,
            AwardQuarter quarter,
            Pageable pageable,
            UserPrincipal principal
    ) {
        List<Long> readablePeriodIds = periodAccess.resolveReadablePeriodIds(cabinetPeriodId, principal);
        if (readablePeriodIds.isEmpty()) {
            return PagedResponse.from(Page.empty(pageable));
        }

        Specification<Award> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(root.get("cabinetPeriod").get("id").in(readablePeriodIds));

            if (awardType != null) {
                predicates.add(cb.equal(root.get("awardType"), awardType));
            }
            if (quarter != null) {
                predicates.add(cb.equal(root.get("quarter"), quarter));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        Page<AwardResponse> page = awardRepository.findAll(spec, pageable).map(this::toResponse);
        return PagedResponse.from(page);
    }

    @Transactional(readOnly = true)
    public AwardResponse getById(Long id, UserPrincipal principal) {
        Award award = awardRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Data penghargaan tidak ditemukan."));
        periodAccess.requireReadPeriod(award.getCabinetPeriod().getId(), principal);
        return toResponse(award);
    }

    @Transactional
    public AwardResponse create(AwardRequest request, UserPrincipal principal) {
        periodAccess.requireWritePeriod(request.getCabinetPeriodId(), principal);

        CabinetPeriod period = cabinetPeriodRepository.findById(request.getCabinetPeriodId())
                .orElseThrow(() -> new ResourceNotFoundException("Periode kabinet tidak ditemukan."));

        validateRecipientExclusive(request);

        Member member = null;
        Division division = null;
        String recipientSummary;

        if (request.getAwardType() == AwardType.BEST_STAFF) {
            if (request.getQuarter() == null) {
                throw new BusinessValidationException("Penghargaan Best Staff wajib menyertakan kuartal (Q1-Q4).");
            }
            if (request.getMemberId() == null) {
                throw new BusinessValidationException("Penghargaan Best Staff wajib mengacu pada anggota (memberId).");
            }
            member = memberRepository.findById(request.getMemberId())
                    .orElseThrow(() -> new ResourceNotFoundException("Anggota tidak ditemukan."));
            if (!member.getCabinetPeriod().getId().equals(period.getId())) {
                throw new BusinessValidationException("Anggota tidak berada pada periode kabinet yang sama.");
            }
            if (awardRepository.existsByCabinetPeriodIdAndAwardTypeAndQuarterAndRankPosition(
                    period.getId(), AwardType.BEST_STAFF, request.getQuarter(), request.getRankPosition())) {
                throw new ConflictException("Peringkat " + request.getRankPosition() + " Best Staff untuk kuartal " + request.getQuarter() + " sudah ditetapkan.");
            }
            recipientSummary = "Anggota '" + member.getFullName() + "' (" + request.getQuarter() + ")";
        } else {
            if (request.getQuarter() != null) {
                throw new BusinessValidationException("Penghargaan Best Division merupakan penghargaan akhir periode tanpa kuartal.");
            }
            if (request.getDivisionId() == null) {
                throw new BusinessValidationException("Penghargaan Best Division wajib mengacu pada divisi (divisionId).");
            }
            division = divisionRepository.findById(request.getDivisionId())
                    .orElseThrow(() -> new ResourceNotFoundException("Divisi tidak ditemukan."));
            if (!division.getCabinetPeriod().getId().equals(period.getId())) {
                throw new BusinessValidationException("Divisi tidak berada pada periode kabinet yang sama.");
            }
            if (awardRepository.existsByCabinetPeriodIdAndAwardTypeAndRankPositionAndQuarterIsNull(
                    period.getId(), AwardType.BEST_DIVISION, request.getRankPosition())) {
                throw new ConflictException("Peringkat " + request.getRankPosition() + " Best Division untuk periode ini sudah ditetapkan.");
            }
            recipientSummary = "Divisi '" + division.getName() + "'";
        }

        User awardedBy = userRepository.findById(principal.getId()).orElse(null);

        Award award = Award.builder()
                .cabinetPeriod(period)
                .awardType(request.getAwardType())
                .quarter(request.getQuarter())
                .member(member)
                .division(division)
                .score(request.getScore().setScale(2, RoundingMode.HALF_UP))
                .rankPosition(request.getRankPosition())
                .notes(request.getNotes())
                .awardedBy(awardedBy)
                .build();

        Award saved = awardRepository.save(award);
        auditLogService.log(
                period,
                AccessAuditAction.CREATE,
                principal,
                "AWARD:" + saved.getId(),
                "Menetapkan penghargaan " + saved.getAwardType() + " peringkat #" + saved.getRankPosition() + " kepada " + recipientSummary + "."
        );
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<AwardRankingItemResponse> getRanking(
            Long cabinetPeriodId,
            AwardType awardType,
            AwardQuarter quarter,
            UserPrincipal principal
    ) {
        periodAccess.requireReadPeriod(cabinetPeriodId, principal);

        if (awardType == AwardType.BEST_STAFF) {
            return buildStaffRanking(cabinetPeriodId, quarter);
        }
        return buildDivisionRanking(cabinetPeriodId);
    }

    private void validateRecipientExclusive(AwardRequest request) {
        boolean hasMember = request.getMemberId() != null;
        boolean hasDivision = request.getDivisionId() != null;
        if (hasMember == hasDivision) {
            throw new BusinessValidationException("AwardRecipient wajib mengacu tepat pada satu entitas: memberId ATAU divisionId (tidak boleh keduanya atau kosong).");
        }
    }

    private List<AwardRankingItemResponse> buildStaffRanking(Long cabinetPeriodId, AwardQuarter quarter) {
        List<MemberEvaluation> evaluations = quarter != null
                ? memberEvaluationRepository.findByCabinetPeriodIdAndQuarter(cabinetPeriodId, quarter)
                : memberEvaluationRepository.findByCabinetPeriodId(cabinetPeriodId);

        Map<Long, List<MemberEvaluation>> byMember = evaluations.stream()
                .collect(Collectors.groupingBy(e -> e.getMember().getId()));

        List<AwardRankingItemResponse> items = new ArrayList<>();
        for (Map.Entry<Long, List<MemberEvaluation>> entry : byMember.entrySet()) {
            List<MemberEvaluation> list = entry.getValue();
            Member member = list.get(0).getMember();
            BigDecimal sum = list.stream()
                    .map(MemberEvaluation::getFinalScore)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal avg = sum.divide(BigDecimal.valueOf(list.size()), 2, RoundingMode.HALF_UP);

            items.add(AwardRankingItemResponse.builder()
                    .awardType(AwardType.BEST_STAFF)
                    .quarter(quarter)
                    .recipientId(member.getId())
                    .recipientName(member.getFullName())
                    .secondaryLabel(member.getDivision().getName())
                    .score(avg)
                    .sampleCount((long) list.size())
                    .build());
        }

        items.sort(Comparator.comparing(AwardRankingItemResponse::getScore).reversed()
                .thenComparing(AwardRankingItemResponse::getRecipientName));

        List<AwardRankingItemResponse> ranked = new ArrayList<>();
        for (int i = 0; i < items.size(); i++) {
            AwardRankingItemResponse item = items.get(i);
            ranked.add(AwardRankingItemResponse.builder()
                    .rankPosition(i + 1)
                    .awardType(item.getAwardType())
                    .quarter(item.getQuarter())
                    .recipientId(item.getRecipientId())
                    .recipientName(item.getRecipientName())
                    .secondaryLabel(item.getSecondaryLabel())
                    .score(item.getScore())
                    .sampleCount(item.getSampleCount())
                    .build());
        }
        return ranked;
    }

    private List<AwardRankingItemResponse> buildDivisionRanking(Long cabinetPeriodId) {
        List<Division> divisions = divisionRepository.findByCabinetPeriodIdAndActiveTrue(cabinetPeriodId);
        List<AwardRankingItemResponse> items = new ArrayList<>();

        for (Division division : divisions) {
            List<DivisionAssessment> assessments = divisionAssessmentRepository
                    .findByCabinetPeriodIdAndQuarter(cabinetPeriodId, null);
            List<DivisionAssessment> divAssessments = divisionAssessmentRepository.findAll().stream()
                    .filter(da -> da.getCabinetPeriod().getId().equals(cabinetPeriodId)
                            && da.getDivision().getId().equals(division.getId()))
                    .toList();

            BigDecimal score;
            long count;
            if (!divAssessments.isEmpty()) {
                BigDecimal sum = divAssessments.stream()
                        .map(DivisionAssessment::getFinalScore)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
                score = sum.divide(BigDecimal.valueOf(divAssessments.size()), 2, RoundingMode.HALF_UP);
                count = divAssessments.size();
            } else {
                List<ProgramMonitoring> monitorings = programMonitoringRepository
                        .findByWorkProgramCabinetPeriodIdAndDivisionId(cabinetPeriodId, division.getId());
                if (monitorings.isEmpty()) {
                    score = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
                    count = 0;
                } else {
                    double avg = monitorings.stream().mapToInt(ProgramMonitoring::getTotalScore).average().orElse(0.0);
                    score = BigDecimal.valueOf(avg).setScale(2, RoundingMode.HALF_UP);
                    count = monitorings.size();
                }
            }

            items.add(AwardRankingItemResponse.builder()
                    .awardType(AwardType.BEST_DIVISION)
                    .recipientId(division.getId())
                    .recipientName(division.getName())
                    .secondaryLabel(division.getHeadName())
                    .score(score)
                    .sampleCount(count)
                    .build());
        }

        items.sort(Comparator.comparing(AwardRankingItemResponse::getScore).reversed()
                .thenComparing(AwardRankingItemResponse::getRecipientName));

        List<AwardRankingItemResponse> ranked = new ArrayList<>();
        for (int i = 0; i < items.size(); i++) {
            AwardRankingItemResponse item = items.get(i);
            ranked.add(AwardRankingItemResponse.builder()
                    .rankPosition(i + 1)
                    .awardType(item.getAwardType())
                    .recipientId(item.getRecipientId())
                    .recipientName(item.getRecipientName())
                    .secondaryLabel(item.getSecondaryLabel())
                    .score(item.getScore())
                    .sampleCount(item.getSampleCount())
                    .build());
        }
        return ranked;
    }

    private AwardResponse toResponse(Award award) {
        Member member = award.getMember();
        Division division = award.getDivision();
        User awardedBy = award.getAwardedBy();

        return AwardResponse.builder()
                .id(award.getId())
                .cabinetPeriodId(award.getCabinetPeriod().getId())
                .cabinetPeriodName(award.getCabinetPeriod().getName())
                .awardType(award.getAwardType())
                .quarter(award.getQuarter())
                .memberId(member != null ? member.getId() : null)
                .memberName(member != null ? member.getFullName() : null)
                .memberNim(member != null ? member.getNim() : null)
                .divisionId(division != null ? division.getId() : null)
                .divisionName(division != null ? division.getName() : null)
                .score(award.getScore())
                .rankPosition(award.getRankPosition())
                .notes(award.getNotes())
                .awardedByUserId(awardedBy != null ? awardedBy.getId() : null)
                .awardedByName(awardedBy != null ? awardedBy.getFullName() : null)
                .awardedAt(award.getAwardedAt())
                .build();
    }
}
