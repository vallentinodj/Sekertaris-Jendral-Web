package com.immapa.management.dto.assessment;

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
public class DivisionAssessmentWeightsDto {

    @NotNull(message = "Bobot monitoring program kerja wajib diisi.")
    @DecimalMin(value = "0.00", message = "Bobot monitoring minimal 0.")
    @DecimalMax(value = "100.00", message = "Bobot monitoring maksimal 100.")
    private BigDecimal monitoringWeight;

    @NotNull(message = "Bobot kehadiran anggota wajib diisi.")
    @DecimalMin(value = "0.00", message = "Bobot kehadiran minimal 0.")
    @DecimalMax(value = "100.00", message = "Bobot kehadiran maksimal 100.")
    private BigDecimal attendanceWeight;

    @NotNull(message = "Bobot kontribusi anggota wajib diisi.")
    @DecimalMin(value = "0.00", message = "Bobot kontribusi minimal 0.")
    @DecimalMax(value = "100.00", message = "Bobot kontribusi maksimal 100.")
    private BigDecimal contributionWeight;
}
