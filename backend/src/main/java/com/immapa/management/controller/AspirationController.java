package com.immapa.management.controller;

import com.immapa.management.dto.aspiration.AspirationResponse;
import com.immapa.management.dto.aspiration.AspirationStatusUpdateRequest;
import com.immapa.management.dto.common.ApiResponse;
import com.immapa.management.dto.common.PagedResponse;
import com.immapa.management.enums.AspirationCategory;
import com.immapa.management.enums.AspirationStatus;
import com.immapa.management.security.UserPrincipal;
import com.immapa.management.service.AspirationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/aspirations")
@RequiredArgsConstructor
@PreAuthorize("isAuthenticated()")
public class AspirationController {

    private final AspirationService aspirationService;

    @GetMapping
    public ResponseEntity<ApiResponse<PagedResponse<AspirationResponse>>> getAll(
            @RequestParam(required = false) Long cabinetPeriodId,
            @RequestParam(required = false) AspirationCategory category,
            @RequestParam(required = false) AspirationStatus status,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "submittedAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        Sort sort = sortDir.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, Math.min(size, 100), sort);
        PagedResponse<AspirationResponse> response = aspirationService.getAspirations(
                cabinetPeriodId, category, status, search, pageable, principal
        );
        return ResponseEntity.ok(ApiResponse.ok("Daftar aspirasi berhasil diambil.", response));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<ApiResponse<AspirationResponse>> updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody AspirationStatusUpdateRequest request,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        AspirationResponse response = aspirationService.updateAspirationStatus(id, request, principal);
        return ResponseEntity.ok(ApiResponse.ok("Status aspirasi berhasil diperbarui.", response));
    }
}
