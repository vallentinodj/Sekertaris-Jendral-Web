package com.immapa.management.dto.report;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MonitoringSummaryReportResponse {

    private Long cabinetPeriodId;
    private String cabinetPeriodName;
    private long totalReports;
    private BigDecimal overallAverageScore;
    private Map<String, Long> countByCategory;
    private List<DivisionMonitoringStat> divisionStats;

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DivisionMonitoringStat {
        private Long divisionId;
        private String divisionName;
        private long reportCount;
        private BigDecimal averageScore;
    }
}
