package com.immapa.management.controller;

import com.immapa.management.dto.common.ApiResponse;
import com.immapa.management.dto.report.*;
import com.immapa.management.security.UserPrincipal;
import com.immapa.management.service.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
@PreAuthorize("isAuthenticated()")
public class ReportController {

    private final ReportService reportService;

    @GetMapping("/dashboard")
    public ResponseEntity<ApiResponse<DashboardReportResponse>> getDashboard(
            @RequestParam(required = false) Long cabinetPeriodId,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        return ResponseEntity.ok(ApiResponse.ok("Laporan dashboard berhasil diambil.", reportService.getDashboardReport(cabinetPeriodId, principal)));
    }

    @GetMapping("/monitoring")
    public ResponseEntity<ApiResponse<MonitoringSummaryReportResponse>> getMonitoring(
            @RequestParam(required = false) Long cabinetPeriodId,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        return ResponseEntity.ok(ApiResponse.ok("Laporan monitoring berhasil diambil.", reportService.getMonitoringReport(cabinetPeriodId, principal)));
    }

    @GetMapping("/members")
    public ResponseEntity<ApiResponse<MemberSummaryReportResponse>> getMembers(
            @RequestParam(required = false) Long cabinetPeriodId,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        return ResponseEntity.ok(ApiResponse.ok("Laporan anggota berhasil diambil.", reportService.getMembersReport(cabinetPeriodId, principal)));
    }

    @GetMapping("/divisions")
    public ResponseEntity<ApiResponse<DivisionSummaryReportResponse>> getDivisions(
            @RequestParam(required = false) Long cabinetPeriodId,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        return ResponseEntity.ok(ApiResponse.ok("Laporan divisi berhasil diambil.", reportService.getDivisionsReport(cabinetPeriodId, principal)));
    }

    @GetMapping("/aspirations")
    public ResponseEntity<ApiResponse<AspirationSummaryReportResponse>> getAspirations(
            @RequestParam(required = false) Long cabinetPeriodId,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        return ResponseEntity.ok(ApiResponse.ok("Laporan aspirasi berhasil diambil.", reportService.getAspirationsReport(cabinetPeriodId, principal)));
    }
}
