package com.immapa.management.dto.aspiration;

import com.immapa.management.enums.AspirationFormStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AspirationFormResponse {

    private Long id;
    private Long cabinetPeriodId;
    private String cabinetPeriodName;
    private String title;
    private String description;
    private String publicToken;
    private AspirationFormStatus status;
    private Boolean allowAnonymous;
    private long responseCount;
    private Long createdByUserId;
    private String createdByName;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
