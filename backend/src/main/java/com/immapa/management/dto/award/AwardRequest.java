package com.immapa.management.dto.award;

import com.immapa.management.enums.AwardQuarter;
import com.immapa.management.enums.AwardType;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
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
public class AwardRequest {

    @NotNull(message = "Periode kabinet wajib diisi.")
    private Long cabinetPeriodId;

    @NotNull(message = "Jenis penghargaan wajib diisi.")
    private AwardType awardType;

    private AwardQuarter quarter;

    private Long memberId;

    private Long divisionId;

    @NotNull(message = "Skor penghargaan wajib diisi.")
    @DecimalMin(value = "0.00", message = "Skor minimal 0.")
    @DecimalMax(value = "100.00", message = "Skor maksimal 100.")
    private BigDecimal score;

    @NotNull(message = "Peringkat wajib diisi.")
    @Min(value = 1, message = "Peringkat minimal 1.")
    private Integer rankPosition;

    private String notes;
}
