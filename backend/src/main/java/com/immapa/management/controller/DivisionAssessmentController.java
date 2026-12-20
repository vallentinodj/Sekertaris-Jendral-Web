package com.immapa.management.controller;

import com.immapa.management.dto.assessment.DivisionAssessmentRequest;
import com.immapa.management.dto.assessment.DivisionAssessmentResponse;
import com.immapa.management.dto.assessment.DivisionAssessmentWeightsDto;
import com.immapa.management.dto.common.ApiResponse;
import com.immapa.management.dto.common.PagedResponse;
import com.immapa.management.enums.AwardQuarter;
import com.immapa.management.security.UserPrincipal;
import com.immapa.management.service.DivisionAssessmentService;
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
@RequestMapping("/api/division-assessments")
@RequiredArgsConstructor
@PreAuthorize("isAuthenticated()")
public class DivisionAssessmentController {

    private final DivisionAssessmentService divisionAssessmentService;

    @GetMapping("/weights")
    public ResponseEntity<ApiResponse<DivisionAssessmentWeightsDto>> getWeights() {
        return ResponseEntity.ok(ApiResponse.ok("Bobot penilaian divisi berhasil diambil.", divisionAssessmentService.getWeights()));
    }

    @PutMapping("/weights")
    public ResponseEntity<ApiResponse<DivisionAssessmentWeightsDto>> updateWeights(
            @Valid @RequestBody DivisionAssessmentWeightsDto request,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        return ResponseEntity.ok(ApiResponse.ok("Bobot penilaian divisi berhasil diperbarui.", divisionAssessmentService.updateWeights(request, principal)));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PagedResponse<DivisionAssessmentResponse>>> getAll(
            @RequestParam(required = false) Long cabinetPeriodId,
            @RequestParam(required = false) Long divisionId,
            @RequestParam(required = false) AwardQuarter quarter,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "finalScore") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        Sort sort = sortDir.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, Math.min(size, 100), sort);
        PagedResponse<DivisionAssessmentResponse> response = divisionAssessmentService.getAll(
                cabinetPeriodId, divisionId, quarter, search, pageable, principal
        );
        return ResponseEntity.ok(ApiResponse.ok("Daftar penilaian divisi berhasil diambil.", response));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<DivisionAssessmentResponse>> getById(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        DivisionAssessmentResponse response = divisionAssessmentService.getById(id, principal);
        return ResponseEntity.ok(ApiResponse.ok("Detail penilaian divisi berhasil diambil.", response));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<DivisionAssessmentResponse>> create(
            @Valid @RequestBody DivisionAssessmentRequest request,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        DivisionAssessmentResponse response = divisionAssessmentService.create(request, principal);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Penilaian divisi berhasil dibuat.", response));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<DivisionAssessmentResponse>> update(
            @PathVariable Long id,
            @Valid @RequestBody DivisionAssessmentRequest request,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        DivisionAssessmentResponse response = divisionAssessmentService.update(id, request, principal);
        return ResponseEntity.ok(ApiResponse.ok("Penilaian divisi berhasil diperbarui.", response));
    }
}
