package com.immapa.management.controller;

import com.immapa.management.dto.assessment.MemberAssessmentRequest;
import com.immapa.management.dto.assessment.MemberAssessmentResponse;
import com.immapa.management.dto.assessment.MemberAssessmentWeightsDto;
import com.immapa.management.dto.common.ApiResponse;
import com.immapa.management.dto.common.PagedResponse;
import com.immapa.management.enums.AwardQuarter;
import com.immapa.management.security.UserPrincipal;
import com.immapa.management.service.MemberAssessmentService;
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
@RequestMapping("/api/member-assessments")
@RequiredArgsConstructor
@PreAuthorize("isAuthenticated()")
public class MemberAssessmentController {

    private final MemberAssessmentService memberAssessmentService;

    @GetMapping("/weights")
    public ResponseEntity<ApiResponse<MemberAssessmentWeightsDto>> getWeights() {
        return ResponseEntity.ok(ApiResponse.ok("Bobot penilaian anggota berhasil diambil.", memberAssessmentService.getWeights()));
    }

    @PutMapping("/weights")
    public ResponseEntity<ApiResponse<MemberAssessmentWeightsDto>> updateWeights(
            @Valid @RequestBody MemberAssessmentWeightsDto request,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        return ResponseEntity.ok(ApiResponse.ok("Bobot penilaian anggota berhasil diperbarui.", memberAssessmentService.updateWeights(request, principal)));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PagedResponse<MemberAssessmentResponse>>> getAll(
            @RequestParam(required = false) Long cabinetPeriodId,
            @RequestParam(required = false) Long divisionId,
            @RequestParam(required = false) Long memberId,
            @RequestParam(required = false) AwardQuarter quarter,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "evaluatedAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        Sort sort = sortDir.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, Math.min(size, 100), sort);
        PagedResponse<MemberAssessmentResponse> response = memberAssessmentService.getAll(
                cabinetPeriodId, divisionId, memberId, quarter, search, pageable, principal
        );
        return ResponseEntity.ok(ApiResponse.ok("Daftar penilaian anggota berhasil diambil.", response));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<MemberAssessmentResponse>> getById(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        MemberAssessmentResponse response = memberAssessmentService.getById(id, principal);
        return ResponseEntity.ok(ApiResponse.ok("Detail penilaian anggota berhasil diambil.", response));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<MemberAssessmentResponse>> create(
            @Valid @RequestBody MemberAssessmentRequest request,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        MemberAssessmentResponse response = memberAssessmentService.create(request, principal);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Penilaian anggota berhasil dibuat.", response));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<MemberAssessmentResponse>> update(
            @PathVariable Long id,
            @Valid @RequestBody MemberAssessmentRequest request,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        MemberAssessmentResponse response = memberAssessmentService.update(id, request, principal);
        return ResponseEntity.ok(ApiResponse.ok("Penilaian anggota berhasil diperbarui.", response));
    }
}
