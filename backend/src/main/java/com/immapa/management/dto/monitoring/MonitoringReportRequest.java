package com.immapa.management.dto.monitoring;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MonitoringReportRequest {

    @NotNull(message = "Program kerja wajib diisi.")
    private Long workProgramId;

    private Long divisionId;

    @Size(max = 150, message = "Nama penanggung jawab maksimal 150 karakter.")
    private String leadName;

    @NotNull(message = "Waktu pelaksanaan kegiatan wajib diisi.")
    private LocalDateTime executionDatetime;

    @NotBlank(message = "Lokasi kegiatan wajib diisi.")
    @Size(max = 200, message = "Lokasi maksimal 200 karakter.")
    private String location;

    @NotNull(message = "Tanggal monitoring wajib diisi.")
    private LocalDate monitoringDate;

    @NotBlank(message = "Nama pengawas wajib diisi.")
    @Size(max = 150, message = "Nama pengawas maksimal 150 karakter.")
    private String supervisorName;

    private Long supervisorUserId;

    private String strengths;
    private String weaknesses;
    private String recommendations;

    @Valid
    @NotEmpty(message = "Penilaian 5 indikator monitoring wajib diisi.")
    private List<MonitoringScoreRequest> scores;
}
