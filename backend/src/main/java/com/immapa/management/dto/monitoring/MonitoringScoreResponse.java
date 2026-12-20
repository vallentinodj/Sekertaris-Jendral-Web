package com.immapa.management.dto.monitoring;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MonitoringScoreResponse {

    private Long id;
    private Long indicatorId;
    private String indicatorCode;
    private String indicatorName;
    private Integer maxScore;
    private Integer score;
    private String evaluationNote;
}
