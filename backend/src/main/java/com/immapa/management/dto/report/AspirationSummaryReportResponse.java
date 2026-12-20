package com.immapa.management.dto.report;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.Map;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AspirationSummaryReportResponse {

    private Long cabinetPeriodId;
    private String cabinetPeriodName;
    private long totalAspirations;
    private long anonymousCount;
    private long identifiedCount;
    private Map<String, Long> countByStatus;
    private Map<String, Long> countByCategory;
}
