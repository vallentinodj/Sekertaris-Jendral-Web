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
public class MemberAssessmentWeightsDto {

    @NotNull(message = "Bobot kehadiran wajib diisi.")
    @DecimalMin(value = "0.00", message = "Bobot kehadiran minimal 0.")
    @DecimalMax(value = "100.00", message = "Bobot kehadiran maksimal 100.")
    private BigDecimal attendanceWeight;

    @NotNull(message = "Bobot partisipasi wajib diisi.")
    @DecimalMin(value = "0.00", message = "Bobot partisipasi minimal 0.")
    @DecimalMax(value = "100.00", message = "Bobot partisipasi maksimal 100.")
    private BigDecimal participationWeight;

    @NotNull(message = "Bobot tanggung jawab wajib diisi.")
    @DecimalMin(value = "0.00", message = "Bobot tanggung jawab minimal 0.")
    @DecimalMax(value = "100.00", message = "Bobot tanggung jawab maksimal 100.")
    private BigDecimal responsibilityWeight;

    @NotNull(message = "Bobot kontribusi wajib diisi.")
    @DecimalMin(value = "0.00", message = "Bobot kontribusi minimal 0.")
    @DecimalMax(value = "100.00", message = "Bobot kontribusi maksimal 100.")
    private BigDecimal contributionWeight;
}
