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
public class MemberSummaryReportResponse {

    private Long cabinetPeriodId;
    private String cabinetPeriodName;
    private long totalMembers;
    private Map<String, Long> countByStatus;
    private List<DivisionMemberStat> divisionStats;
    private BigDecimal averageAttendanceScore;
    private BigDecimal averageFinalScore;

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DivisionMemberStat {
        private Long divisionId;
        private String divisionName;
        private long totalMembers;
        private long activeMembers;
    }
}
