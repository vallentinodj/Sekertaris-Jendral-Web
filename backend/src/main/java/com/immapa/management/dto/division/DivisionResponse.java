package com.immapa.management.dto.division;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DivisionResponse {

    private Long id;
    private Long cabinetPeriodId;
    private String cabinetPeriodName;
    private String name;
    private String headName;
    private String description;
    private Boolean active;
    private long activeMemberCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
