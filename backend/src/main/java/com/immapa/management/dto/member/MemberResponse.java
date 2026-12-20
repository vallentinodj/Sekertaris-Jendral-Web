package com.immapa.management.dto.member;

import com.immapa.management.enums.MemberStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MemberResponse {

    private Long id;
    private Long cabinetPeriodId;
    private String cabinetPeriodName;
    private Long divisionId;
    private String divisionName;
    private String fullName;
    private String nim;
    private String roleTitle;
    private String batchYear;
    private LocalDate joinDate;
    private MemberStatus status;
    private String email;
    private String phone;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
