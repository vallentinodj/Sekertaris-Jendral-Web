package com.immapa.management.controller;

import com.immapa.management.dto.aspiration.AspirationFormRequest;
import com.immapa.management.dto.aspiration.AspirationFormResponse;
import com.immapa.management.dto.aspiration.AspirationFormStatusRequest;
import com.immapa.management.dto.aspiration.AspirationResponse;
import com.immapa.management.dto.common.ApiResponse;
import com.immapa.management.dto.common.PagedResponse;
import com.immapa.management.enums.AspirationFormStatus;
import com.immapa.management.security.UserPrincipal;
import com.immapa.management.service.AspirationService;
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
@RequestMapping("/api/aspiration-forms")
@RequiredArgsConstructor
@PreAuthorize("isAuthenticated()")
public class AspirationFormController {

    private final AspirationService aspirationService;

    @GetMapping
    public ResponseEntity<ApiResponse<PagedResponse<AspirationFormResponse>>> getForms(
            @RequestParam(required = false) Long cabinetPeriodId,
            @RequestParam(required = false) AspirationFormStatus status,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        Sort sort = sortDir.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, Math.min(size, 100), sort);
        PagedResponse<AspirationFormResponse> response = aspirationService.getForms(cabinetPeriodId, status, search, pageable, principal);
        return ResponseEntity.ok(ApiResponse.ok("Daftar formulir aspirasi berhasil diambil.", response));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<AspirationFormResponse>> createForm(
            @Valid @RequestBody AspirationFormRequest request,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        AspirationFormResponse response = aspirationService.createForm(request, principal);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Formulir aspirasi berhasil dibuat.", response));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<AspirationFormResponse>> updateForm(
            @PathVariable Long id,
            @Valid @RequestBody AspirationFormRequest request,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        AspirationFormResponse response = aspirationService.updateForm(id, request, principal);
        return ResponseEntity.ok(ApiResponse.ok("Formulir aspirasi berhasil diperbarui.", response));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<ApiResponse<AspirationFormResponse>> updateFormStatus(
            @PathVariable Long id,
            @Valid @RequestBody AspirationFormStatusRequest request,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        AspirationFormResponse response = aspirationService.updateFormStatus(id, request, principal);
        return ResponseEntity.ok(ApiResponse.ok("Status formulir aspirasi berhasil diperbarui.", response));
    }

    @GetMapping("/{id}/responses")
    public ResponseEntity<ApiResponse<PagedResponse<AspirationResponse>>> getFormResponses(
            @PathVariable Long id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        Pageable pageable = PageRequest.of(page, Math.min(size, 100));
        PagedResponse<AspirationResponse> response = aspirationService.getFormResponses(id, pageable, principal);
        return ResponseEntity.ok(ApiResponse.ok("Daftar respons formulir aspirasi berhasil diambil.", response));
    }
}
