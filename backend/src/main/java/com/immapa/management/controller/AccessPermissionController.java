package com.immapa.management.controller;

import com.immapa.management.dto.access.AccessPermissionRequest;
import com.immapa.management.dto.access.AccessPermissionResponse;
import com.immapa.management.dto.common.ApiResponse;
import com.immapa.management.dto.common.PagedResponse;
import com.immapa.management.security.UserPrincipal;
import com.immapa.management.service.AccessPermissionService;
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
@RequestMapping("/api/access-permissions")
@RequiredArgsConstructor
@PreAuthorize("isAuthenticated()")
public class AccessPermissionController {

    private final AccessPermissionService accessPermissionService;

    @GetMapping
    public ResponseEntity<ApiResponse<PagedResponse<AccessPermissionResponse>>> getAll(
            @RequestParam(required = false) Long cabinetPeriodId,
            @RequestParam(required = false) Boolean activeOnly,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        Pageable pageable = PageRequest.of(page, Math.min(size, 100), Sort.by("grantedAt").descending());
        PagedResponse<AccessPermissionResponse> response = accessPermissionService.getAll(cabinetPeriodId, activeOnly, pageable, principal);
        return ResponseEntity.ok(ApiResponse.ok("Daftar izin akses periode berhasil diambil.", response));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<AccessPermissionResponse>> grantAccess(
            @Valid @RequestBody AccessPermissionRequest request,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        AccessPermissionResponse response = accessPermissionService.grantAccess(request, principal);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Akses READ_ONLY periode berhasil diberikan.", response));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> revokeAccess(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        accessPermissionService.revokeAccess(id, principal);
        return ResponseEntity.ok(ApiResponse.ok("Akses periode berhasil dicabut.", null));
    }
}
