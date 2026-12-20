package com.immapa.management.dto.member;

import com.immapa.management.enums.MemberStatus;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MemberRequest {

    @NotNull(message = "Periode kabinet wajib diisi.")
    private Long cabinetPeriodId;

    @NotNull(message = "Divisi wajib diisi.")
    private Long divisionId;

    @NotBlank(message = "Nama lengkap anggota wajib diisi.")
    @Size(max = 150, message = "Nama lengkap maksimal 150 karakter.")
    private String fullName;

    @NotBlank(message = "NIM wajib diisi.")
    @Size(max = 50, message = "NIM maksimal 50 karakter.")
    private String nim;

    @NotBlank(message = "Jabatan anggota wajib diisi.")
    @Size(max = 100, message = "Jabatan maksimal 100 karakter.")
    private String roleTitle;

    @NotBlank(message = "Angkatan wajib diisi.")
    @Size(max = 20, message = "Angkatan maksimal 20 karakter.")
    private String batchYear;

    @NotNull(message = "Tanggal bergabung wajib diisi.")
    private LocalDate joinDate;

    private MemberStatus status;

    @Email(message = "Format email tidak valid.")
    @Size(max = 150, message = "Email maksimal 150 karakter.")
    private String email;

    @Size(max = 30, message = "Nomor telepon maksimal 30 karakter.")
    private String phone;
}
