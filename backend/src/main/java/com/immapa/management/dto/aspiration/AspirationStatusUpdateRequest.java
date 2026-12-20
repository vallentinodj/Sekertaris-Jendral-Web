package com.immapa.management.dto.aspiration;

import com.immapa.management.enums.AspirationStatus;
import jakarta.validation.constraints.NotNull;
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
public class AspirationStatusUpdateRequest {

    @NotNull(message = "Status aspirasi wajib diisi.")
    private AspirationStatus status;

    private String internalNote;
}
