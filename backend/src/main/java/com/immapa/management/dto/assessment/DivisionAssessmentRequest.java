package com.immapa.management.dto.assessment;

import com.immapa.management.enums.AwardQuarter;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DivisionAssessmentRequest {

    @NotNull(message = "Periode kabinet wajib diisi.")
    private Long cabinetPeriodId;

    @NotNull(message = "Divisi wajib diisi.")
    private Long divisionId;

    @NotNull(message = "Kuartal penilaian wajib diisi.")
    private AwardQuarter quarter;

    @DecimalMin(value = "0.00", message = "Rata-rata monitoring minimal 0.")
    @DecimalMax(value = "100.00", message = "Rata-rata monitoring maksimal 100.")
    private BigDecimal programMonitoringAvg;

    @DecimalMin(value = "0.00", message = "Rata-rata kehadiran anggota minimal 0.")
    @DecimalMax(value = "100.00", message = "Rata-rata kehadiran anggota maksimal 100.")
    private BigDecimal memberAttendanceAvg;

    @DecimalMin(value = "0.00", message = "Rata-rata kontribusi anggota minimal 0.")
    @DecimalMax(value = "100.00", message = "Rata-rata kontribusi anggota maksimal 100.")
    private BigDecimal memberContributionAvg;

    private String evaluatorNote;
}
