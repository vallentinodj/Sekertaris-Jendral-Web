package com.immapa.management.dto.aspiration;

import com.immapa.management.enums.AspirationFormStatus;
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
public class AspirationFormStatusRequest {

    @NotNull(message = "Status formulir wajib diisi.")
    private AspirationFormStatus status;
}
