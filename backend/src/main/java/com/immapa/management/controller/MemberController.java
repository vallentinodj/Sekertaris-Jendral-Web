package com.immapa.management.controller;

import com.immapa.management.dto.common.ApiResponse;
import com.immapa.management.dto.common.PagedResponse;
import com.immapa.management.dto.member.MemberRequest;
import com.immapa.management.dto.member.MemberResponse;
import com.immapa.management.dto.member.MemberStatusHistoryResponse;
import com.immapa.management.dto.member.MemberStatusUpdateRequest;
import com.immapa.management.enums.MemberStatus;
import com.immapa.management.security.UserPrincipal;
import com.immapa.management.service.MemberService;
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
@RequestMapping("/api/members")
@RequiredArgsConstructor
@PreAuthorize("isAuthenticated()")
public class MemberController {

    private final MemberService memberService;

    @GetMapping
    public ResponseEntity<ApiResponse<PagedResponse<MemberResponse>>> getAll(
            @RequestParam(required = false) Long cabinetPeriodId,
            @RequestParam(required = false) Long divisionId,
            @RequestParam(required = false) MemberStatus status,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "fullName") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        Sort sort = sortDir.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, Math.min(size, 100), sort);
        PagedResponse<MemberResponse> response = memberService.getAll(cabinetPeriodId, divisionId, status, search, pageable, principal);
        return ResponseEntity.ok(ApiResponse.ok("Daftar anggota berhasil diambil.", response));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<MemberResponse>> getById(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        MemberResponse response = memberService.getById(id, principal);
        return ResponseEntity.ok(ApiResponse.ok("Detail anggota berhasil diambil.", response));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<MemberResponse>> create(
            @Valid @RequestBody MemberRequest request,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        MemberResponse response = memberService.create(request, principal);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Anggota berhasil ditambahkan.", response));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<MemberResponse>> update(
            @PathVariable Long id,
            @Valid @RequestBody MemberRequest request,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        MemberResponse response = memberService.update(id, request, principal);
        return ResponseEntity.ok(ApiResponse.ok("Data anggota berhasil diperbarui.", response));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<ApiResponse<MemberResponse>> updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody MemberStatusUpdateRequest request,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        MemberResponse response = memberService.updateStatus(id, request, principal);
        return ResponseEntity.ok(ApiResponse.ok("Status anggota berhasil diperbarui dan tercatat di riwayat keanggotaan.", response));
    }

    @GetMapping("/{id}/history")
    public ResponseEntity<ApiResponse<List<MemberStatusHistoryResponse>>> getHistory(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        List<MemberStatusHistoryResponse> response = memberService.getHistory(id, principal);
        return ResponseEntity.ok(ApiResponse.ok("Riwayat keanggotaan berhasil diambil.", response));
    }
}
