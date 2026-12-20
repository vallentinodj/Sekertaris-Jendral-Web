package com.immapa.management.dto.award;

import com.immapa.management.enums.AwardQuarter;
import com.immapa.management.enums.AwardType;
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
public class AwardResponse {

    private Long id;
    private Long cabinetPeriodId;
    private String cabinetPeriodName;
    private AwardType awardType;
    private AwardQuarter quarter;
    private Long memberId;
    private String memberName;
    private String memberNim;
    private Long divisionId;
    private String divisionName;
    private BigDecimal score;
    private Integer rankPosition;
    private String notes;
    private Long awardedByUserId;
    private String awardedByName;
    private LocalDateTime awardedAt;
}
