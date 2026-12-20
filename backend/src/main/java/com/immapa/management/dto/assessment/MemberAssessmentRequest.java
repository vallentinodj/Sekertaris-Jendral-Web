package com.immapa.management.dto.assessment;

import com.immapa.management.enums.AwardQuarter;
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
public class MemberAssessmentRequest {

    @NotNull(message = "Periode kabinet wajib diisi.")
    private Long cabinetPeriodId;

    @NotNull(message = "Anggota wajib diisi.")
    private Long memberId;

    @NotNull(message = "Program kerja wajib diisi.")
    private Long workProgramId;

    @NotNull(message = "Skor kehadiran wajib diisi.")
    @Min(value = 0, message = "Skor kehadiran minimal 0.")
    @Max(value = 100, message = "Skor kehadiran maksimal 100.")
    private Integer attendanceScore;

    @NotNull(message = "Skor partisipasi wajib diisi.")
    @Min(value = 0, message = "Skor partisipasi minimal 0.")
    @Max(value = 100, message = "Skor partisipasi maksimal 100.")
    private Integer participationScore;

    @NotNull(message = "Skor tanggung jawab wajib diisi.")
    @Min(value = 0, message = "Skor tanggung jawab minimal 0.")
    @Max(value = 100, message = "Skor tanggung jawab maksimal 100.")
    private Integer responsibilityScore;

    @NotNull(message = "Skor kontribusi wajib diisi.")
    @Min(value = 0, message = "Skor kontribusi minimal 0.")
    @Max(value = 100, message = "Skor kontribusi maksimal 100.")
    private Integer contributionScore;

    private String evaluatorNote;

    @NotNull(message = "Kuartal penilaian wajib diisi.")
    private AwardQuarter quarter;
}
