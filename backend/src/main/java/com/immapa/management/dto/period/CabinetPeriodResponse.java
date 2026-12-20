package com.immapa.management.dto.period;

import com.immapa.management.enums.PeriodStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CabinetPeriodResponse {

    private Long id;
    private String name;
    private Integer startYear;
    private Integer endYear;
    private PeriodStatus status;
    private Boolean isActive;
    private Long ownerUserId;
    private String ownerUsername;
    private String ownerFullName;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
