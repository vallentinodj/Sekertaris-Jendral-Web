package com.immapa.management.dto.workprogram;

import com.immapa.management.enums.WorkProgramStatus;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WorkProgramRequest {

    @NotNull(message = "Periode kabinet wajib diisi.")
    private Long cabinetPeriodId;

    @NotNull(message = "Divisi wajib diisi.")
    private Long divisionId;

    @NotBlank(message = "Nama program kerja wajib diisi.")
    @Size(max = 200, message = "Nama program kerja maksimal 200 karakter.")
    private String name;

    @NotBlank(message = "Nama penanggung jawab wajib diisi.")
    @Size(max = 150, message = "Nama penanggung jawab maksimal 150 karakter.")
    private String leadName;

    private Long leadMemberId;

    @NotNull(message = "Tanggal pelaksanaan wajib diisi.")
    private LocalDate scheduledDate;

    @NotNull(message = "Waktu pelaksanaan wajib diisi.")
    private LocalTime scheduledTime;

    @NotBlank(message = "Lokasi pelaksanaan wajib diisi.")
    @Size(max = 200, message = "Lokasi maksimal 200 karakter.")
    private String location;

    private String description;

    private WorkProgramStatus status;

    @Valid
    private List<WorkProgramMemberRequest> members;
}
