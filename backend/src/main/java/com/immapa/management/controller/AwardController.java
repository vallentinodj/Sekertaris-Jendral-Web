package com.immapa.management.controller;

import com.immapa.management.dto.award.AwardRankingItemResponse;
import com.immapa.management.dto.award.AwardRequest;
import com.immapa.management.dto.award.AwardResponse;
import com.immapa.management.dto.common.ApiResponse;
import com.immapa.management.dto.common.PagedResponse;
import com.immapa.management.enums.AwardQuarter;
import com.immapa.management.enums.AwardType;
import com.immapa.management.security.UserPrincipal;
import com.immapa.management.service.AwardService;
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
@RequestMapping("/api/awards")
@RequiredArgsConstructor
@PreAuthorize("isAuthenticated()")
public class AwardController {

    private final AwardService awardService;

    @GetMapping
    public ResponseEntity<ApiResponse<PagedResponse<AwardResponse>>> getAll(
            @RequestParam(required = false) Long cabinetPeriodId,
            @RequestParam(required = false) AwardType awardType,
            @RequestParam(required = false) AwardQuarter quarter,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "awardedAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        Sort sort = sortDir.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, Math.min(size, 100), sort);
        PagedResponse<AwardResponse> response = awardService.getAll(cabinetPeriodId, awardType, quarter, pageable, principal);
        return ResponseEntity.ok(ApiResponse.ok("Daftar penghargaan berhasil diambil.", response));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<AwardResponse>> getById(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        AwardResponse response = awardService.getById(id, principal);
        return ResponseEntity.ok(ApiResponse.ok("Detail penghargaan berhasil diambil.", response));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<AwardResponse>> create(
            @Valid @RequestBody AwardRequest request,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        AwardResponse response = awardService.create(request, principal);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Penghargaan berhasil ditetapkan.", response));
    }

    @GetMapping("/ranking")
    public ResponseEntity<ApiResponse<List<AwardRankingItemResponse>>> getRanking(
            @RequestParam Long cabinetPeriodId,
            @RequestParam AwardType awardType,
            @RequestParam(required = false) AwardQuarter quarter,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        List<AwardRankingItemResponse> response = awardService.getRanking(cabinetPeriodId, awardType, quarter, principal);
        return ResponseEntity.ok(ApiResponse.ok("Peringkat kandidat penghargaan berhasil diambil.", response));
    }
}
