package com.immapa.management.dto.monitoring;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MonitoringIndicatorResponse {

    private Long id;
    private String code;
    private String name;
    private String description;
    private Integer maxScore;
    private Integer orderIndex;
}
