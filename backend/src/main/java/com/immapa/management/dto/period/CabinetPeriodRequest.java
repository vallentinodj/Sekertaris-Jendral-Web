package com.immapa.management.dto.period;

import com.immapa.management.enums.PeriodStatus;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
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
public class CabinetPeriodRequest {

    @NotBlank(message = "Nama periode kabinet wajib diisi.")
    @Size(max = 100, message = "Nama periode kabinet maksimal 100 karakter.")
    private String name;

    @NotNull(message = "Tahun mulai wajib diisi.")
    @Min(value = 2000, message = "Tahun mulai minimal 2000.")
    @Max(value = 2100, message = "Tahun mulai maksimal 2100.")
    private Integer startYear;

    @NotNull(message = "Tahun selesai wajib diisi.")
    @Min(value = 2000, message = "Tahun selesai minimal 2000.")
    @Max(value = 2100, message = "Tahun selesai maksimal 2100.")
    private Integer endYear;

    @NotNull(message = "Status periode kabinet wajib diisi.")
    private PeriodStatus status;

    private Boolean isActive;
}
