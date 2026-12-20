package com.immapa.management.dto.monitoring;

import com.immapa.management.enums.MonitoringCategory;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MonitoringReportResponse {

    private Long id;
    private Long cabinetPeriodId;
    private Long workProgramId;
    private String workProgramName;
    private Long divisionId;
    private String divisionName;
    private String leadName;
    private LocalDateTime executionDatetime;
    private String location;
    private LocalDate monitoringDate;
    private String supervisorName;
    private Long supervisorUserId;
    private Integer totalScore;
    private MonitoringCategory category;
    private String categoryLabel;
    private String strengths;
    private String weaknesses;
    private String recommendations;
    private List<MonitoringScoreResponse> scores;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
