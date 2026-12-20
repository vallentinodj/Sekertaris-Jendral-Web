package com.immapa.management.service;

import com.immapa.management.dto.common.PagedResponse;
import com.immapa.management.dto.division.DivisionRequest;
import com.immapa.management.dto.division.DivisionResponse;
import com.immapa.management.entity.CabinetPeriod;
import com.immapa.management.entity.Division;
import com.immapa.management.enums.AccessAuditAction;
import com.immapa.management.enums.MemberStatus;
import com.immapa.management.exception.ConflictException;
import com.immapa.management.exception.ResourceNotFoundException;
import com.immapa.management.repository.CabinetPeriodRepository;
import com.immapa.management.repository.DivisionRepository;
import com.immapa.management.repository.MemberRepository;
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
public class DivisionService {

    private final DivisionRepository divisionRepository;
    private final CabinetPeriodRepository cabinetPeriodRepository;
    private final MemberRepository memberRepository;
    private final PeriodAccessAuthorizationService periodAccess;
    private final AuditLogService auditLogService;

    @Transactional(readOnly = true)
    public PagedResponse<DivisionResponse> getAll(
            Long cabinetPeriodId,
            String search,
            Boolean active,
            Pageable pageable,
            UserPrincipal principal
    ) {
        List<Long> readablePeriodIds = periodAccess.resolveReadablePeriodIds(cabinetPeriodId, principal);
        if (readablePeriodIds.isEmpty()) {
            return PagedResponse.from(Page.empty(pageable));
        }

        Specification<Division> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(root.get("cabinetPeriod").get("id").in(readablePeriodIds));

            if (StringUtils.hasText(search)) {
                String pattern = "%" + search.trim().toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("name")), pattern),
                        cb.like(cb.lower(root.get("headName")), pattern)
                ));
            }
            if (active != null) {
                predicates.add(cb.equal(root.get("active"), active));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        Page<DivisionResponse> page = divisionRepository.findAll(spec, pageable)
                .map(this::toResponse);
        return PagedResponse.from(page);
    }

    @Transactional(readOnly = true)
    public DivisionResponse getById(Long id, UserPrincipal principal) {
        Division division = divisionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Divisi tidak ditemukan."));
        periodAccess.requireReadPeriod(division.getCabinetPeriod().getId(), principal);
        return toResponse(division);
    }

    @Transactional
    public DivisionResponse create(DivisionRequest request, UserPrincipal principal) {
        periodAccess.requireWritePeriod(request.getCabinetPeriodId(), principal);

        CabinetPeriod period = cabinetPeriodRepository.findById(request.getCabinetPeriodId())
                .orElseThrow(() -> new ResourceNotFoundException("Periode kabinet tidak ditemukan."));

        String normalizedName = request.getName().trim();
        if (divisionRepository.existsByCabinetPeriodIdAndNameIgnoreCase(period.getId(), normalizedName)) {
            throw new ConflictException("Nama divisi sudah ada pada periode kabinet ini.");
        }

        Division division = Division.builder()
                .cabinetPeriod(period)
                .name(normalizedName)
                .headName(request.getHeadName().trim())
                .description(request.getDescription())
                .active(request.getActive() != null ? request.getActive() : true)
                .build();

        Division saved = divisionRepository.save(division);
        auditLogService.log(
                period,
                AccessAuditAction.CREATE,
                principal,
                "DIVISION:" + saved.getId(),
                "Menambahkan divisi '" + saved.getName() + "' dengan ketua '" + saved.getHeadName() + "'."
        );
        return toResponse(saved);
    }

    @Transactional
    public DivisionResponse update(Long id, DivisionRequest request, UserPrincipal principal) {
        Division division = divisionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Divisi tidak ditemukan."));

        periodAccess.requireWritePeriod(division.getCabinetPeriod().getId(), principal);
        if (!division.getCabinetPeriod().getId().equals(request.getCabinetPeriodId())) {
            periodAccess.requireWritePeriod(request.getCabinetPeriodId(), principal);
        }

        CabinetPeriod targetPeriod = cabinetPeriodRepository.findById(request.getCabinetPeriodId())
                .orElseThrow(() -> new ResourceNotFoundException("Periode kabinet tidak ditemukan."));

        String normalizedName = request.getName().trim();
        if (divisionRepository.existsByCabinetPeriodIdAndNameIgnoreCaseAndIdNot(targetPeriod.getId(), normalizedName, id)) {
            throw new ConflictException("Nama divisi sudah ada pada periode kabinet ini.");
        }

        division.setCabinetPeriod(targetPeriod);
        division.setName(normalizedName);
        division.setHeadName(request.getHeadName().trim());
        division.setDescription(request.getDescription());
        if (request.getActive() != null) {
            division.setActive(request.getActive());
        }

        Division saved = divisionRepository.save(division);
        auditLogService.log(
                targetPeriod,
                AccessAuditAction.UPDATE,
                principal,
                "DIVISION:" + saved.getId(),
                "Memperbarui divisi '" + saved.getName() + "'."
        );
        return toResponse(saved);
    }

    private DivisionResponse toResponse(Division division) {
        long activeCount = memberRepository.countByDivisionIdAndStatus(division.getId(), MemberStatus.AKTIF);
        return DivisionResponse.builder()
                .id(division.getId())
                .cabinetPeriodId(division.getCabinetPeriod().getId())
                .cabinetPeriodName(division.getCabinetPeriod().getName())
                .name(division.getName())
                .headName(division.getHeadName())
                .description(division.getDescription())
                .active(division.getActive())
                .activeMemberCount(activeCount)
                .createdAt(division.getCreatedAt())
                .updatedAt(division.getUpdatedAt())
                .build();
    }
}
