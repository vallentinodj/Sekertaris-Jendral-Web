package com.immapa.management.dto.access;

import com.immapa.management.enums.AccessPermission;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AccessPermissionRequest {

    @NotNull(message = "Periode kabinet wajib diisi.")
    private Long cabinetPeriodId;

    @NotBlank(message = "Identifier penerima akses (username atau email SEKJEN) wajib diisi.")
    @Size(max = 150, message = "Identifier penerima maksimal 150 karakter.")
    private String granteeIdentifier;

    private AccessPermission permissionLevel;
}
