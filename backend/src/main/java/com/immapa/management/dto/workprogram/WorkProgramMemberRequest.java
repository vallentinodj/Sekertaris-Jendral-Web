package com.immapa.management.dto.workprogram;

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
public class WorkProgramMemberRequest {

    @NotNull(message = "Anggota wajib dipilih.")
    private Long memberId;

    @NotBlank(message = "Peran tugas wajib diisi.")
    @Size(max = 120, message = "Peran tugas maksimal 120 karakter.")
    private String taskRole;

    private String taskDescription;
}
