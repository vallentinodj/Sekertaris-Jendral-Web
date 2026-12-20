package com.immapa.management.controller;

import com.immapa.management.dto.common.ApiResponse;
import com.immapa.management.dto.common.PagedResponse;
import com.immapa.management.dto.period.CabinetPeriodRequest;
import com.immapa.management.dto.period.CabinetPeriodResponse;
import com.immapa.management.enums.PeriodStatus;
import com.immapa.management.security.UserPrincipal;
import com.immapa.management.service.CabinetPeriodService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cabinet-periods")
@RequiredArgsConstructor
@PreAuthorize("isAuthenticated()")
public class CabinetPeriodController {

    private final CabinetPeriodService cabinetPeriodService;

    @GetMapping
    public ResponseEntity<ApiResponse<PagedResponse<CabinetPeriodResponse>>> getAll(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) PeriodStatus status,
            @RequestParam(required = false) Boolean isActive,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "startYear") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        Sort sort = sortDir.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, Math.min(size, 100), sort);
        PagedResponse<CabinetPeriodResponse> response = cabinetPeriodService.getAll(search, status, isActive, pageable, principal);
        return ResponseEntity.ok(ApiResponse.ok("Daftar periode kabinet berhasil diambil.", response));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<CabinetPeriodResponse>> getById(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        CabinetPeriodResponse response = cabinetPeriodService.getById(id, principal);
        return ResponseEntity.ok(ApiResponse.ok("Detail periode kabinet berhasil diambil.", response));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<CabinetPeriodResponse>> create(
            @Valid @RequestBody CabinetPeriodRequest request,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        CabinetPeriodResponse response = cabinetPeriodService.create(request, principal);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Periode kabinet berhasil dibuat.", response));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<CabinetPeriodResponse>> update(
            @PathVariable Long id,
            @Valid @RequestBody CabinetPeriodRequest request,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        CabinetPeriodResponse response = cabinetPeriodService.update(id, request, principal);
        return ResponseEntity.ok(ApiResponse.ok("Periode kabinet berhasil diperbarui.", response));
    }
}
