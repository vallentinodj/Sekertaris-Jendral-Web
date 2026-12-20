package com.immapa.management.controller;

import com.immapa.management.dto.common.ApiResponse;
import com.immapa.management.dto.common.PagedResponse;
import com.immapa.management.dto.workprogram.*;
import com.immapa.management.enums.WorkProgramStatus;
import com.immapa.management.security.UserPrincipal;
import com.immapa.management.service.WorkProgramService;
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
@RequestMapping("/api/work-programs")
@RequiredArgsConstructor
@PreAuthorize("isAuthenticated()")
public class WorkProgramController {

    private final WorkProgramService workProgramService;

    @GetMapping
    public ResponseEntity<ApiResponse<PagedResponse<WorkProgramResponse>>> getAll(
            @RequestParam(required = false) Long cabinetPeriodId,
            @RequestParam(required = false) Long divisionId,
            @RequestParam(required = false) WorkProgramStatus status,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "scheduledDate") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        Sort sort = sortDir.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, Math.min(size, 100), sort);
        PagedResponse<WorkProgramResponse> response = workProgramService.getAll(cabinetPeriodId, divisionId, status, search, pageable, principal);
        return ResponseEntity.ok(ApiResponse.ok("Daftar program kerja berhasil diambil.", response));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<WorkProgramResponse>> getById(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        WorkProgramResponse response = workProgramService.getById(id, principal);
        return ResponseEntity.ok(ApiResponse.ok("Detail program kerja berhasil diambil.", response));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<WorkProgramResponse>> create(
            @Valid @RequestBody WorkProgramRequest request,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        WorkProgramResponse response = workProgramService.create(request, principal);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Program kerja berhasil dibuat.", response));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<WorkProgramResponse>> update(
            @PathVariable Long id,
            @Valid @RequestBody WorkProgramRequest request,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        WorkProgramResponse response = workProgramService.update(id, request, principal);
        return ResponseEntity.ok(ApiResponse.ok("Program kerja berhasil diperbarui.", response));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<ApiResponse<WorkProgramResponse>> updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody WorkProgramStatusUpdateRequest request,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        WorkProgramResponse response = workProgramService.updateStatus(id, request, principal);
        return ResponseEntity.ok(ApiResponse.ok("Status program kerja berhasil diperbarui.", response));
    }

    @GetMapping("/{id}/members")
    public ResponseEntity<ApiResponse<List<WorkProgramMemberResponse>>> getMembers(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        List<WorkProgramMemberResponse> response = workProgramService.getMembers(id, principal);
        return ResponseEntity.ok(ApiResponse.ok("Daftar anggota program kerja berhasil diambil.", response));
    }

    @PostMapping("/{id}/members")
    public ResponseEntity<ApiResponse<WorkProgramMemberResponse>> addMember(
            @PathVariable Long id,
            @Valid @RequestBody WorkProgramMemberRequest request,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        WorkProgramMemberResponse response = workProgramService.addMember(id, request, principal);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Anggota berhasil ditambahkan ke program kerja.", response));
    }

    @PutMapping("/{id}/members/{memberId}")
    public ResponseEntity<ApiResponse<WorkProgramMemberResponse>> updateMember(
            @PathVariable Long id,
            @PathVariable Long memberId,
            @Valid @RequestBody WorkProgramMemberRequest request,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        WorkProgramMemberResponse response = workProgramService.updateMember(id, memberId, request, principal);
        return ResponseEntity.ok(ApiResponse.ok("Tugas anggota program kerja berhasil diperbarui.", response));
    }

    @DeleteMapping("/{id}/members/{memberId}")
    public ResponseEntity<ApiResponse<Void>> removeMember(
            @PathVariable Long id,
            @PathVariable Long memberId,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        workProgramService.removeMember(id, memberId, principal);
        return ResponseEntity.ok(ApiResponse.ok("Anggota berhasil dihapus dari program kerja.", null));
    }
}
