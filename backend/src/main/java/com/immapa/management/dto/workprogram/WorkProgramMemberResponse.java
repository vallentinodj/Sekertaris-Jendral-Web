package com.immapa.management.dto.workprogram;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WorkProgramMemberResponse {

    private Long id;
    private Long workProgramId;
    private Long memberId;
    private String memberName;
    private String memberNim;
    private String divisionName;
    private String taskRole;
    private String taskDescription;
    private LocalDateTime assignedAt;
}
