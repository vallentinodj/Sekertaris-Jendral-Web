package com.immapa.management.dto.member;

import com.immapa.management.enums.MemberStatus;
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
public class MemberStatusUpdateRequest {

    @NotNull(message = "Status baru wajib diisi.")
    private MemberStatus status;

    private String reason;
}
