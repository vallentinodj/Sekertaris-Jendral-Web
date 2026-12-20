package com.immapa.management.service;

import com.immapa.management.dto.common.PagedResponse;
import com.immapa.management.dto.monitoring.*;
import com.immapa.management.entity.Division;
import com.immapa.management.entity.MonitoringIndicator;
import com.immapa.management.entity.ProgramMonitoring;
import com.immapa.management.entity.ProgramMonitoringScore;
import com.immapa.management.entity.User;
import com.immapa.management.entity.WorkProgram;
import com.immapa.management.enums.AccessAuditAction;
import com.immapa.management.enums.MonitoringCategory;
import com.immapa.management.exception.BusinessValidationException;
import com.immapa.management.exception.ResourceNotFoundException;
import com.immapa.management.repository.DivisionRepository;
import com.immapa.management.repository.MonitoringIndicatorRepository;
import com.immapa.management.repository.ProgramMonitoringRepository;
import com.immapa.management.repository.ProgramMonitoringScoreRepository;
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

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MonitoringService {

    private static final int MIN_INDICATOR_SCORE = 1;
    private static final int MAX_INDICATOR_SCORE = 20;

    private final ProgramMonitoringRepository programMonitoringRepository;
    private final ProgramMonitoringScoreRepository programMonitoringScoreRepository;
    private final MonitoringIndicatorRepository monitoringIndicatorRepository;
    private final WorkProgramRepository workProgramRepository;
    private final DivisionRepository divisionRepository;
    private final UserRepository userRepository;
    private final PeriodAccessAuthorizationService periodAccess;
    private final AuditLogService auditLogService;

    @Transactional(readOnly = true)
    public List<MonitoringIndicatorResponse> getIndicators() {
        return monitoringIndicatorRepository.findByActiveTrueOrderByOrderIndexAsc().stream()
                .map(ind -> MonitoringIndicatorResponse.builder()
                        .id(ind.getId())
                        .code(ind.getCode())
                        .name(ind.getName())
                        .description(ind.getDescription())
                        .maxScore(ind.getMaxScore())
                        .orderIndex(ind.getOrderIndex())
                        .build())
                .toList();
    }

    @Transactional(readOnly = true)
    public PagedResponse<MonitoringReportResponse> getAll(
            Long cabinetPeriodId,
            Long divisionId,
            Long workProgramId,
            MonitoringCategory category,
            String search,
            Pageable pageable,
            UserPrincipal principal
    ) {
        List<Long> readablePeriodIds = periodAccess.resolveReadablePeriodIds(cabinetPeriodId, principal);
        if (readablePeriodIds.isEmpty()) {
            return PagedResponse.from(Page.empty(pageable));
        }

        Specification<ProgramMonitoring> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(root.get("workProgram").get("cabinetPeriod").get("id").in(readablePeriodIds));

            if (divisionId != null) {
                predicates.add(cb.equal(root.get("division").get("id"), divisionId));
            }
            if (workProgramId != null) {
                predicates.add(cb.equal(root.get("workProgram").get("id"), workProgramId));
            }
            if (category != null) {
                predicates.add(cb.equal(root.get("category"), category));
            }
            if (StringUtils.hasText(search)) {
                String pattern = "%" + search.trim().toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("workProgram").get("name")), pattern),
                        cb.like(cb.lower(root.get("leadName")), pattern),
                        cb.like(cb.lower(root.get("supervisorName")), pattern),
                        cb.like(cb.lower(root.get("location")), pattern)
                ));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        Page<MonitoringReportResponse> page = programMonitoringRepository.findAll(spec, pageable)
                .map(this::toResponse);
        return PagedResponse.from(page);
    }

    @Transactional(readOnly = true)
    public MonitoringReportResponse getById(Long id, UserPrincipal principal) {
        ProgramMonitoring monitoring = programMonitoringRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Laporan monitoring tidak ditemukan."));
        periodAccess.requireReadPeriod(monitoring.getWorkProgram().getCabinetPeriod().getId(), principal);
        return toResponse(monitoring);
    }

    @Transactional
    public MonitoringReportResponse create(MonitoringReportRequest request, UserPrincipal principal) {
        WorkProgram workProgram = workProgramRepository.findById(request.getWorkProgramId())
                .orElseThrow(() -> new ResourceNotFoundException("Program kerja tidak ditemukan."));

        Long periodId = workProgram.getCabinetPeriod().getId();
        periodAccess.requireWritePeriod(periodId, principal);

        Division division = resolveDivision(request.getDivisionId(), workProgram);
        User supervisor = resolveSupervisor(request.getSupervisorUserId());

        Map<Long, MonitoringIndicator> activeIndicators = getActiveIndicatorMap();
        ValidatedScores validated = validateAndCalculateScores(request.getScores(), activeIndicators);

        String leadName = StringUtils.hasText(request.getLeadName())
                ? request.getLeadName().trim()
                : workProgram.getLeadName();

        ProgramMonitoring monitoring = ProgramMonitoring.builder()
                .workProgram(workProgram)
                .division(division)
                .leadName(leadName)
                .executionDatetime(request.getExecutionDatetime())
                .location(request.getLocation().trim())
                .monitoringDate(request.getMonitoringDate())
                .supervisorName(request.getSupervisorName().trim())
                .supervisorUser(supervisor)
                .totalScore(validated.totalScore())
                .category(validated.category())
                .strengths(request.getStrengths())
                .weaknesses(request.getWeaknesses())
                .recommendations(request.getRecommendations())
                .build();

        ProgramMonitoring saved = programMonitoringRepository.save(monitoring);
        saveScores(saved, request.getScores(), activeIndicators);

        auditLogService.log(
                workProgram.getCabinetPeriod(),
                AccessAuditAction.CREATE,
                principal,
                "MONITORING:" + saved.getId(),
                "Membuat laporan monitoring program kerja '" + workProgram.getName() + "' dengan skor total " + saved.getTotalScore() + " (" + saved.getCategory() + ")."
        );
        return toResponse(saved);
    }

    @Transactional
    public MonitoringReportResponse update(Long id, MonitoringReportRequest request, UserPrincipal principal) {
        ProgramMonitoring monitoring = programMonitoringRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Laporan monitoring tidak ditemukan."));

        periodAccess.requireWritePeriod(monitoring.getWorkProgram().getCabinetPeriod().getId(), principal);

        WorkProgram workProgram = workProgramRepository.findById(request.getWorkProgramId())
                .orElseThrow(() -> new ResourceNotFoundException("Program kerja tidak ditemukan."));

        if (!monitoring.getWorkProgram().getCabinetPeriod().getId().equals(workProgram.getCabinetPeriod().getId())) {
            periodAccess.requireWritePeriod(workProgram.getCabinetPeriod().getId(), principal);
        }

        Division division = resolveDivision(request.getDivisionId(), workProgram);
        User supervisor = resolveSupervisor(request.getSupervisorUserId());

        Map<Long, MonitoringIndicator> activeIndicators = getActiveIndicatorMap();
        ValidatedScores validated = validateAndCalculateScores(request.getScores(), activeIndicators);

        String leadName = StringUtils.hasText(request.getLeadName())
                ? request.getLeadName().trim()
                : workProgram.getLeadName();

        monitoring.setWorkProgram(workProgram);
        monitoring.setDivision(division);
        monitoring.setLeadName(leadName);
        monitoring.setExecutionDatetime(request.getExecutionDatetime());
        monitoring.setLocation(request.getLocation().trim());
        monitoring.setMonitoringDate(request.getMonitoringDate());
        monitoring.setSupervisorName(request.getSupervisorName().trim());
        monitoring.setSupervisorUser(supervisor);
        monitoring.setTotalScore(validated.totalScore());
        monitoring.setCategory(validated.category());
        monitoring.setStrengths(request.getStrengths());
        monitoring.setWeaknesses(request.getWeaknesses());
        monitoring.setRecommendations(request.getRecommendations());

        ProgramMonitoring saved = programMonitoringRepository.save(monitoring);
        programMonitoringScoreRepository.deleteByProgramMonitoringId(saved.getId());
        programMonitoringScoreRepository.flush();
        saveScores(saved, request.getScores(), activeIndicators);

        auditLogService.log(
                workProgram.getCabinetPeriod(),
                AccessAuditAction.UPDATE,
                principal,
                "MONITORING:" + saved.getId(),
                "Memperbarui laporan monitoring program kerja '" + workProgram.getName() + "' dengan skor total " + saved.getTotalScore() + " (" + saved.getCategory() + ")."
        );
        return toResponse(saved);
    }

    private Division resolveDivision(Long divisionId, WorkProgram workProgram) {
        if (divisionId == null) {
            return workProgram.getDivision();
        }
        Division division = divisionRepository.findById(divisionId)
                .orElseThrow(() -> new ResourceNotFoundException("Divisi tidak ditemukan."));
        if (!division.getCabinetPeriod().getId().equals(workProgram.getCabinetPeriod().getId())) {
            throw new BusinessValidationException("Divisi tidak berada pada periode kabinet yang sama dengan program kerja.");
        }
        return division;
    }

    private User resolveSupervisor(Long supervisorUserId) {
        if (supervisorUserId == null) {
            return null;
        }
        return userRepository.findById(supervisorUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Pengguna pengawas tidak ditemukan."));
    }

    private Map<Long, MonitoringIndicator> getActiveIndicatorMap() {
        List<MonitoringIndicator> indicators = monitoringIndicatorRepository.findByActiveTrueOrderByOrderIndexAsc();
        if (indicators.size() != 5) {
            throw new BusinessValidationException("Konfigurasi 5 indikator monitoring tetap belum lengkap di database.");
        }
        return indicators.stream()
                .collect(Collectors.toMap(MonitoringIndicator::getId, Function.identity()));
    }

    private ValidatedScores validateAndCalculateScores(
            List<MonitoringScoreRequest> scoreRequests,
            Map<Long, MonitoringIndicator> activeIndicators
    ) {
        if (scoreRequests == null || scoreRequests.size() != activeIndicators.size()) {
            throw new BusinessValidationException("Laporan monitoring wajib menilai tepat " + activeIndicators.size() + " indikator tetap.");
        }

        Map<Long, Integer> seenScores = new HashMap<>();
        int totalScore = 0;

        for (MonitoringScoreRequest scoreReq : scoreRequests) {
            MonitoringIndicator indicator = activeIndicators.get(scoreReq.getIndicatorId());
            if (indicator == null) {
                throw new BusinessValidationException("Indikator monitoring dengan ID " + scoreReq.getIndicatorId() + " tidak valid atau tidak aktif.");
            }
            if (seenScores.containsKey(indicator.getId())) {
                throw new BusinessValidationException("Indikator '" + indicator.getName() + "' tidak boleh dinilai lebih dari satu kali.");
            }

            int score = scoreReq.getScore();
            int maxScore = indicator.getMaxScore() != null ? indicator.getMaxScore() : MAX_INDICATOR_SCORE;
            if (score < MIN_INDICATOR_SCORE || score > maxScore) {
                throw new BusinessValidationException(
                        "Skor indikator '" + indicator.getName() + "' harus berada di antara " + MIN_INDICATOR_SCORE + " dan " + maxScore + "."
                );
            }

            seenScores.put(indicator.getId(), score);
            totalScore += score;
        }

        MonitoringCategory category = determineCategory(totalScore);
        return new ValidatedScores(totalScore, category);
    }

    private MonitoringCategory determineCategory(int totalScore) {
        if (totalScore >= 85) {
            return MonitoringCategory.SANGAT_BAIK;
        }
        if (totalScore >= 70) {
            return MonitoringCategory.BAIK;
        }
        if (totalScore >= 60) {
            return MonitoringCategory.CUKUP;
        }
        return MonitoringCategory.PERLU_PERBAIKAN;
    }

    private String formatCategoryLabel(MonitoringCategory category) {
        return switch (category) {
            case SANGAT_BAIK -> "Sangat Baik";
            case BAIK -> "Baik";
            case CUKUP -> "Cukup";
            case PERLU_PERBAIKAN -> "Perlu Perbaikan";
        };
    }

    private void saveScores(
            ProgramMonitoring monitoring,
            List<MonitoringScoreRequest> scoreRequests,
            Map<Long, MonitoringIndicator> activeIndicators
    ) {
        for (MonitoringScoreRequest scoreReq : scoreRequests) {
            ProgramMonitoringScore scoreEntity = ProgramMonitoringScore.builder()
                    .programMonitoring(monitoring)
                    .indicator(activeIndicators.get(scoreReq.getIndicatorId()))
                    .score(scoreReq.getScore())
                    .evaluationNote(scoreReq.getEvaluationNote())
                    .build();
            programMonitoringScoreRepository.save(scoreEntity);
        }
    }

    private MonitoringReportResponse toResponse(ProgramMonitoring monitoring) {
        List<MonitoringScoreResponse> scoreResponses = programMonitoringScoreRepository
                .findByProgramMonitoringId(monitoring.getId()).stream()
                .map(s -> MonitoringScoreResponse.builder()
                        .id(s.getId())
                        .indicatorId(s.getIndicator().getId())
                        .indicatorCode(s.getIndicator().getCode())
                        .indicatorName(s.getIndicator().getName())
                        .maxScore(s.getIndicator().getMaxScore())
                        .score(s.getScore())
                        .evaluationNote(s.getEvaluationNote())
                        .build())
                .toList();

        return MonitoringReportResponse.builder()
                .id(monitoring.getId())
                .cabinetPeriodId(monitoring.getWorkProgram().getCabinetPeriod().getId())
                .workProgramId(monitoring.getWorkProgram().getId())
                .workProgramName(monitoring.getWorkProgram().getName())
                .divisionId(monitoring.getDivision().getId())
                .divisionName(monitoring.getDivision().getName())
                .leadName(monitoring.getLeadName())
                .executionDatetime(monitoring.getExecutionDatetime())
                .location(monitoring.getLocation())
                .monitoringDate(monitoring.getMonitoringDate())
                .supervisorName(monitoring.getSupervisorName())
                .supervisorUserId(monitoring.getSupervisorUser() != null ? monitoring.getSupervisorUser().getId() : null)
                .totalScore(monitoring.getTotalScore())
                .category(monitoring.getCategory())
                .categoryLabel(formatCategoryLabel(monitoring.getCategory()))
                .strengths(monitoring.getStrengths())
                .weaknesses(monitoring.getWeaknesses())
                .recommendations(monitoring.getRecommendations())
                .scores(scoreResponses)
                .createdAt(monitoring.getCreatedAt())
                .updatedAt(monitoring.getUpdatedAt())
                .build();
    }

    private record ValidatedScores(int totalScore, MonitoringCategory category) {
    }
}
