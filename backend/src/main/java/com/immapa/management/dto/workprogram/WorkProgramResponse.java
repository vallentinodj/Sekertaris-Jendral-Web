package com.immapa.management.dto.workprogram;

import com.immapa.management.enums.WorkProgramStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WorkProgramResponse {

    private Long id;
    private Long cabinetPeriodId;
    private String cabinetPeriodName;
    private Long divisionId;
    private String divisionName;
    private String name;
    private String leadName;
    private Long leadMemberId;
    private LocalDate scheduledDate;
    private LocalTime scheduledTime;
    private String location;
    private String description;
    private WorkProgramStatus status;
    private List<WorkProgramMemberResponse> members;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
