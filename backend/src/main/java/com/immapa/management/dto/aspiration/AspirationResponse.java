package com.immapa.management.dto.aspiration;

import com.immapa.management.enums.AspirationCategory;
import com.immapa.management.enums.AspirationStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AspirationResponse {

    private Long id;
    private Long cabinetPeriodId;
    private String cabinetPeriodName;
    private Long aspirationFormId;
    private String aspirationFormTitle;
    private Boolean isAnonymous;
    private String senderName;
    private Long memberId;
    private Long divisionId;
    private String divisionName;
    private AspirationCategory category;
    private String title;
    private String body;
    private String suggestion;
    private AspirationStatus status;
    private LocalDateTime submittedAt;
    private LocalDateTime updatedAt;
}
