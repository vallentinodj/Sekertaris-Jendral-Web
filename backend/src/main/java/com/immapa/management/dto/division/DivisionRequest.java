package com.immapa.management.dto.division;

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
public class DivisionRequest {

    @NotNull(message = "Periode kabinet wajib diisi.")
    private Long cabinetPeriodId;

    @NotBlank(message = "Nama divisi wajib diisi.")
    @Size(max = 150, message = "Nama divisi maksimal 150 karakter.")
    private String name;

    @NotBlank(message = "Nama ketua divisi wajib diisi.")
    @Size(max = 150, message = "Nama ketua divisi maksimal 150 karakter.")
    private String headName;

    private String description;

    private Boolean active;
}
