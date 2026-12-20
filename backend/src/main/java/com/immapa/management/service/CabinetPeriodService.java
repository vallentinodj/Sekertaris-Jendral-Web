package com.immapa.management.service;

import com.immapa.management.dto.common.PagedResponse;
import com.immapa.management.dto.period.CabinetPeriodRequest;
import com.immapa.management.dto.period.CabinetPeriodResponse;
import com.immapa.management.entity.CabinetPeriod;
import com.immapa.management.entity.User;
import com.immapa.management.enums.AccessAuditAction;
import com.immapa.management.enums.PeriodStatus;
import com.immapa.management.exception.BusinessValidationException;
import com.immapa.management.exception.ConflictException;
import com.immapa.management.exception.ResourceNotFoundException;
import com.immapa.management.repository.CabinetPeriodRepository;
import com.immapa.management.repository.UserRepository;
import com.immapa.management.security.PeriodAccessAuthorizationService;
import com.immapa.management.security.UserPrincipal;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CabinetPeriodService {

    private final CabinetPeriodRepository cabinetPeriodRepository;
    private final UserRepository userRepository;
    private final PeriodAccessAuthorizationService periodAccess;
    private final AuditLogService auditLogService;

    @Transactional(readOnly = true)
    public PagedResponse<CabinetPeriodResponse> getAll(
            String search,
            PeriodStatus status,
            Boolean isActive,
            Pageable pageable,
            UserPrincipal principal
    ) {
        List<Long> readableIds = periodAccess.resolveReadablePeriodIds(null, principal);
        if (readableIds.isEmpty()) {
            return PagedResponse.from(Page.empty(pageable));
        }

        Specification<CabinetPeriod> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(root.get("id").in(readableIds));

            if (StringUtils.hasText(search)) {
                String pattern = "%" + search.trim().toLowerCase() + "%";
                predicates.add(cb.like(cb.lower(root.get("name")), pattern));
            }
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            if (isActive != null) {
                predicates.add(cb.equal(root.get("isActive"), isActive));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        Page<CabinetPeriodResponse> page = cabinetPeriodRepository.findAll(spec, pageable)
                .map(this::toResponse);
        return PagedResponse.from(page);
    }

    @Transactional(readOnly = true)
    public CabinetPeriodResponse getById(Long id, UserPrincipal principal) {
        periodAccess.requireReadPeriod(id, principal);
        CabinetPeriod period = cabinetPeriodRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Periode kabinet tidak ditemukan."));
        return toResponse(period);
    }

    @Transactional
    public CabinetPeriodResponse create(CabinetPeriodRequest request, UserPrincipal principal) {
        periodAccess.requireSekjen(principal);
        validateYears(request.getStartYear(), request.getEndYear());

        String normalizedName = request.getName().trim();
        if (cabinetPeriodRepository.existsByNameIgnoreCase(normalizedName)) {
            throw new ConflictException("Nama periode kabinet sudah digunakan.");
        }

        User owner = userRepository.findById(principal.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Pengguna tidak ditemukan."));

        boolean activeFlag = Boolean.TRUE.equals(request.getIsActive());
        if (activeFlag) {
            deactivateOtherActivePeriods(null);
        }

        CabinetPeriod period = CabinetPeriod.builder()
                .name(normalizedName)
                .startYear(request.getStartYear())
                .endYear(request.getEndYear())
                .status(request.getStatus())
                .ownerUser(owner)
                .isActive(activeFlag)
                .build();

        CabinetPeriod saved = cabinetPeriodRepository.save(period);
        auditLogService.log(
                saved,
                AccessAuditAction.CREATE,
                principal,
                "CABINET_PERIOD:" + saved.getId(),
                "Membuat periode kabinet '" + saved.getName() + "' (" + saved.getStartYear() + "-" + saved.getEndYear() + ")."
        );
        return toResponse(saved);
    }

    @Transactional
    public CabinetPeriodResponse update(Long id, CabinetPeriodRequest request, UserPrincipal principal) {
        periodAccess.requireWritePeriod(id, principal);
        validateYears(request.getStartYear(), request.getEndYear());

        CabinetPeriod period = cabinetPeriodRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Periode kabinet tidak ditemukan."));

        String normalizedName = request.getName().trim();
        if (cabinetPeriodRepository.existsByNameIgnoreCaseAndIdNot(normalizedName, id)) {
            throw new ConflictException("Nama periode kabinet sudah digunakan.");
        }

        boolean activeFlag = request.getIsActive() != null ? request.getIsActive() : Boolean.TRUE.equals(period.getIsActive());
        if (activeFlag) {
            deactivateOtherActivePeriods(id);
        }

        period.setName(normalizedName);
        period.setStartYear(request.getStartYear());
        period.setEndYear(request.getEndYear());
        period.setStatus(request.getStatus());
        period.setIsActive(activeFlag);

        CabinetPeriod saved = cabinetPeriodRepository.save(period);
        auditLogService.log(
                saved,
                AccessAuditAction.UPDATE,
                principal,
                "CABINET_PERIOD:" + saved.getId(),
                "Memperbarui periode kabinet '" + saved.getName() + "' (status: " + saved.getStatus() + ", aktif: " + saved.getIsActive() + ")."
        );
        return toResponse(saved);
    }

    private void validateYears(Integer startYear, Integer endYear) {
        if (endYear < startYear) {
            throw new BusinessValidationException("Tahun selesai tidak boleh lebih kecil dari tahun mulai.");
        }
    }

    private void deactivateOtherActivePeriods(Long excludeId) {
        cabinetPeriodRepository.findByIsActiveTrue().ifPresent(existing -> {
            if (excludeId == null || !existing.getId().equals(excludeId)) {
                existing.setIsActive(false);
                cabinetPeriodRepository.save(existing);
            }
        });
    }

    private CabinetPeriodResponse toResponse(CabinetPeriod period) {
        User owner = period.getOwnerUser();
        return CabinetPeriodResponse.builder()
                .id(period.getId())
                .name(period.getName())
                .startYear(period.getStartYear())
                .endYear(period.getEndYear())
                .status(period.getStatus())
                .isActive(period.getIsActive())
                .ownerUserId(owner != null ? owner.getId() : null)
                .ownerUsername(owner != null ? owner.getUsername() : null)
                .ownerFullName(owner != null ? owner.getFullName() : null)
                .createdAt(period.getCreatedAt())
                .updatedAt(period.getUpdatedAt())
                .build();
    }
}
