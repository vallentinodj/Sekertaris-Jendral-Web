package com.immapa.management.dto.access;

import com.immapa.management.enums.AccessPermission;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AccessPermissionResponse {

    private Long id;
    private Long cabinetPeriodId;
    private String cabinetPeriodName;
    private String granteeIdentifier;
    private Long granteeUserId;
    private String granteeFullName;
    private AccessPermission permissionLevel;
    private Boolean active;
    private Long grantedByUserId;
    private String grantedByName;
    private LocalDateTime grantedAt;
    private LocalDateTime revokedAt;
}
