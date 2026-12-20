package com.immapa.management.controller;

import com.immapa.management.dto.common.ApiResponse;
import com.immapa.management.dto.common.PagedResponse;
import com.immapa.management.dto.division.DivisionRequest;
import com.immapa.management.dto.division.DivisionResponse;
import com.immapa.management.security.UserPrincipal;
import com.immapa.management.service.DivisionService;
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
@RequestMapping("/api/divisions")
@RequiredArgsConstructor
@PreAuthorize("isAuthenticated()")
public class DivisionController {

    private final DivisionService divisionService;

    @GetMapping
    public ResponseEntity<ApiResponse<PagedResponse<DivisionResponse>>> getAll(
            @RequestParam(required = false) Long cabinetPeriodId,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Boolean active,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "name") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        Sort sort = sortDir.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, Math.min(size, 100), sort);
        PagedResponse<DivisionResponse> response = divisionService.getAll(cabinetPeriodId, search, active, pageable, principal);
        return ResponseEntity.ok(ApiResponse.ok("Daftar divisi berhasil diambil.", response));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<DivisionResponse>> getById(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        DivisionResponse response = divisionService.getById(id, principal);
        return ResponseEntity.ok(ApiResponse.ok("Detail divisi berhasil diambil.", response));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<DivisionResponse>> create(
            @Valid @RequestBody DivisionRequest request,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        DivisionResponse response = divisionService.create(request, principal);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Divisi berhasil dibuat.", response));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<DivisionResponse>> update(
            @PathVariable Long id,
            @Valid @RequestBody DivisionRequest request,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        DivisionResponse response = divisionService.update(id, request, principal);
        return ResponseEntity.ok(ApiResponse.ok("Divisi berhasil diperbarui.", response));
    }
}
