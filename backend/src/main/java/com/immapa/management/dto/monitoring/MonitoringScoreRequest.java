package com.immapa.management.dto.monitoring;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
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
public class MonitoringScoreRequest {

    @NotNull(message = "ID indikator wajib diisi.")
    private Long indicatorId;

    @NotNull(message = "Skor indikator wajib diisi.")
    @Min(value = 1, message = "Skor indikator minimal 1.")
    @Max(value = 20, message = "Skor indikator maksimal 20.")
    private Integer score;

    private String evaluationNote;
}
