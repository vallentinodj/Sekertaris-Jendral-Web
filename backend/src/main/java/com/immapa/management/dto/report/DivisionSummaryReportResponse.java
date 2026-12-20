package com.immapa.management.dto.report;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DivisionSummaryReportResponse {

    private Long cabinetPeriodId;
    private String cabinetPeriodName;
    private long totalDivisions;
    private List<DivisionDetailStat> divisions;

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DivisionDetailStat {
        private Long divisionId;
        private String divisionName;
        private String headName;
        private long activeMemberCount;
        private long workProgramCount;
        private long monitoringCount;
        private BigDecimal averageMonitoringScore;
        private BigDecimal averageAssessmentScore;
    }
}
