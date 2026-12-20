package com.immapa.management.dto.aspiration;

import com.immapa.management.enums.AspirationCategory;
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
public class PublicAspirationSubmitRequest {

    private Boolean isAnonymous;

    @Size(max = 150, message = "Nama pengirim maksimal 150 karakter.")
    private String senderName;

    private Long memberId;

    private Long divisionId;

    @NotNull(message = "Kategori aspirasi wajib diisi.")
    private AspirationCategory category;

    @NotBlank(message = "Judul aspirasi wajib diisi.")
    @Size(max = 200, message = "Judul aspirasi maksimal 200 karakter.")
    private String title;

    @NotBlank(message = "Isi aspirasi wajib diisi.")
    @Size(max = 5000, message = "Isi aspirasi maksimal 5000 karakter.")
    private String body;

    @Size(max = 3000, message = "Saran maksimal 3000 karakter.")
    private String suggestion;
}
