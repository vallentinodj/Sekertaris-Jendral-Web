package com.immapa.management.dto.workprogram;

import com.immapa.management.enums.WorkProgramStatus;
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
public class WorkProgramStatusUpdateRequest {

    @NotNull(message = "Status baru program kerja wajib diisi.")
    private WorkProgramStatus status;
}
