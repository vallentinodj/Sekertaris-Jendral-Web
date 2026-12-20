package com.immapa.management.dto.award;

import com.immapa.management.enums.AwardQuarter;
import com.immapa.management.enums.AwardType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AwardRankingItemResponse {

    private Integer rankPosition;
    private AwardType awardType;
    private AwardQuarter quarter;
    private Long recipientId;
    private String recipientName;
    private String secondaryLabel;
    private BigDecimal score;
    private Long sampleCount;
}
