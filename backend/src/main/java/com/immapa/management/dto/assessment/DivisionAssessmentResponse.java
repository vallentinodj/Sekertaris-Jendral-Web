package com.immapa.management.dto.assessment;

import com.immapa.management.enums.AwardQuarter;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DivisionAssessmentResponse {

    private Long id;
    private Long cabinetPeriodId;
    private String cabinetPeriodName;
    private Long divisionId;
    private String divisionName;
    private AwardQuarter quarter;

    private BigDecimal programMonitoringAvg;
    private BigDecimal memberAttendanceAvg;
    private BigDecimal memberContributionAvg;

    private DivisionAssessmentWeightsDto weightsUsed;
    private BigDecimal finalScore;
    private String evaluatorNote;
    private Long evaluatedByUserId;
    private String evaluatedByName;
    private LocalDateTime evaluatedAt;
    private LocalDateTime updatedAt;
}
