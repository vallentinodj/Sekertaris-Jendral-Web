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
public class MemberAssessmentResponse {

    private Long id;
    private Long cabinetPeriodId;
    private String cabinetPeriodName;
    private Long memberId;
    private String memberName;
    private String memberNim;
    private Long divisionId;
    private String divisionName;
    private Long workProgramId;
    private String workProgramName;

    // Separated attendance data vs contribution metrics
    private Integer attendanceScore;
    private Integer participationScore;
    private Integer responsibilityScore;
    private Integer contributionScore;
    private BigDecimal contributionAverageScore;

    private MemberAssessmentWeightsDto weightsUsed;
    private BigDecimal finalScore;
    private String evaluatorNote;
    private AwardQuarter quarter;
    private Long evaluatedByUserId;
    private String evaluatedByName;
    private LocalDateTime evaluatedAt;
}
