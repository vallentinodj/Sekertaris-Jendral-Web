package com.immapa.management.dto.report;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Map;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardReportResponse {

    private Long cabinetPeriodId;
    private String cabinetPeriodName;
    private long totalDivisions;
    private long activeMembers;
    private long totalMembers;
    private long totalWorkPrograms;
    private Map<String, Long> workProgramsByStatus;
    private long totalMonitorings;
    private BigDecimal averageMonitoringScore;
    private Map<String, Long> monitoringByCategory;
    private long totalAspirations;
    private Map<String, Long> aspirationsByStatus;
}
