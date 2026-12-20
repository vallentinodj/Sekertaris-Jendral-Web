package com.immapa.management.dto.aspiration;

import com.immapa.management.enums.AspirationFormStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PublicAspirationFormResponse {

    private String title;
    private String description;
    private String cabinetPeriodName;
    private AspirationFormStatus status;
    private Boolean allowAnonymous;
    private List<DivisionOption> divisions;

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DivisionOption {
        private Long id;
        private String name;
    }
}
