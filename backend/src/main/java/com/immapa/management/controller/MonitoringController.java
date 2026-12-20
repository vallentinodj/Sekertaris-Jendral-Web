package com.immapa.management.controller;

import com.immapa.management.dto.common.ApiResponse;
import com.immapa.management.dto.common.PagedResponse;
import com.immapa.management.dto.monitoring.MonitoringIndicatorResponse;
import com.immapa.management.dto.monitoring.MonitoringReportRequest;
import com.immapa.management.dto.monitoring.MonitoringReportResponse;
import com.immapa.management.enums.MonitoringCategory;
import com.immapa.management.security.UserPrincipal;
import com.immapa.management.service.MonitoringService;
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

import java.util.List;

@RestController
@RequestMapping("/api/monitoring")
@RequiredArgsConstructor
@PreAuthorize("isAuthenticated()")
public class MonitoringController {

    private final MonitoringService monitoringService;

    @GetMapping("/indicators")
    public ResponseEntity<ApiResponse<List<MonitoringIndicatorResponse>>> getIndicators() {
        List<MonitoringIndicatorResponse> response = monitoringService.getIndicators();
        return ResponseEntity.ok(ApiResponse.ok("Daftar indikator monitoring berhasil diambil.", response));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PagedResponse<MonitoringReportResponse>>> getAll(
            @RequestParam(required = false) Long cabinetPeriodId,
            @RequestParam(required = false) Long divisionId,
            @RequestParam(required = false) Long workProgramId,
            @RequestParam(required = false) MonitoringCategory category,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "monitoringDate") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        Sort sort = sortDir.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, Math.min(size, 100), sort);
        PagedResponse<MonitoringReportResponse> response = monitoringService.getAll(
                cabinetPeriodId, divisionId, workProgramId, category, search, pageable, principal
        );
        return ResponseEntity.ok(ApiResponse.ok("Daftar laporan monitoring berhasil diambil.", response));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<MonitoringReportResponse>> getById(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        MonitoringReportResponse response = monitoringService.getById(id, principal);
        return ResponseEntity.ok(ApiResponse.ok("Detail laporan monitoring berhasil diambil.", response));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<MonitoringReportResponse>> create(
            @Valid @RequestBody MonitoringReportRequest request,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        MonitoringReportResponse response = monitoringService.create(request, principal);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Laporan monitoring berhasil dibuat.", response));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<MonitoringReportResponse>> update(
            @PathVariable Long id,
            @Valid @RequestBody MonitoringReportRequest request,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        MonitoringReportResponse response = monitoringService.update(id, request, principal);
        return ResponseEntity.ok(ApiResponse.ok("Laporan monitoring berhasil diperbarui.", response));
    }
}
