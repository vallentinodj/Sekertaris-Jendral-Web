package com.immapa.management.dto.aspiration;

import com.immapa.management.enums.AspirationFormStatus;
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
public class AspirationFormRequest {

    @NotNull(message = "Periode kabinet wajib diisi.")
    private Long cabinetPeriodId;

    @NotBlank(message = "Judul formulir aspirasi wajib diisi.")
    @Size(max = 200, message = "Judul formulir maksimal 200 karakter.")
    private String title;

    private String description;

    private AspirationFormStatus status;

    private Boolean allowAnonymous;
}
