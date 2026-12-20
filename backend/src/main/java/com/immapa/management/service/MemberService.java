package com.immapa.management.service;

import com.immapa.management.dto.common.PagedResponse;
import com.immapa.management.dto.member.MemberRequest;
import com.immapa.management.dto.member.MemberResponse;
import com.immapa.management.dto.member.MemberStatusHistoryResponse;
import com.immapa.management.dto.member.MemberStatusUpdateRequest;
import com.immapa.management.entity.CabinetPeriod;
import com.immapa.management.entity.Division;
import com.immapa.management.entity.Member;
import com.immapa.management.entity.MemberStatusHistory;
import com.immapa.management.entity.User;
import com.immapa.management.enums.AccessAuditAction;
import com.immapa.management.enums.MemberStatus;
import com.immapa.management.exception.BusinessValidationException;
import com.immapa.management.exception.ConflictException;
import com.immapa.management.exception.ResourceNotFoundException;
import com.immapa.management.repository.CabinetPeriodRepository;
import com.immapa.management.repository.DivisionRepository;
import com.immapa.management.repository.MemberRepository;
import com.immapa.management.repository.MemberStatusHistoryRepository;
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
public class MemberService {

    private final MemberRepository memberRepository;
    private final MemberStatusHistoryRepository memberStatusHistoryRepository;
    private final CabinetPeriodRepository cabinetPeriodRepository;
    private final DivisionRepository divisionRepository;
    private final UserRepository userRepository;
    private final PeriodAccessAuthorizationService periodAccess;
    private final AuditLogService auditLogService;

    @Transactional(readOnly = true)
    public PagedResponse<MemberResponse> getAll(
            Long cabinetPeriodId,
            Long divisionId,
            MemberStatus status,
            String search,
            Pageable pageable,
            UserPrincipal principal
    ) {
        List<Long> readablePeriodIds = periodAccess.resolveReadablePeriodIds(cabinetPeriodId, principal);
        if (readablePeriodIds.isEmpty()) {
            return PagedResponse.from(Page.empty(pageable));
        }

        Specification<Member> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(root.get("cabinetPeriod").get("id").in(readablePeriodIds));

            if (divisionId != null) {
                predicates.add(cb.equal(root.get("division").get("id"), divisionId));
            }
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            if (StringUtils.hasText(search)) {
                String pattern = "%" + search.trim().toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("fullName")), pattern),
                        cb.like(cb.lower(root.get("nim")), pattern),
                        cb.like(cb.lower(root.get("roleTitle")), pattern)
                ));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        Page<MemberResponse> page = memberRepository.findAll(spec, pageable)
                .map(this::toResponse);
        return PagedResponse.from(page);
    }

    @Transactional(readOnly = true)
    public MemberResponse getById(Long id, UserPrincipal principal) {
        Member member = memberRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Anggota tidak ditemukan."));
        periodAccess.requireReadPeriod(member.getCabinetPeriod().getId(), principal);
        return toResponse(member);
    }

    @Transactional
    public MemberResponse create(MemberRequest request, UserPrincipal principal) {
        periodAccess.requireWritePeriod(request.getCabinetPeriodId(), principal);

        CabinetPeriod period = cabinetPeriodRepository.findById(request.getCabinetPeriodId())
                .orElseThrow(() -> new ResourceNotFoundException("Periode kabinet tidak ditemukan."));

        Division division = divisionRepository.findById(request.getDivisionId())
                .orElseThrow(() -> new ResourceNotFoundException("Divisi tidak ditemukan."));

        if (!division.getCabinetPeriod().getId().equals(period.getId())) {
            throw new BusinessValidationException("Divisi yang dipilih tidak berada pada periode kabinet yang sama.");
        }

        String normalizedNim = request.getNim().trim();
        if (memberRepository.existsByCabinetPeriodIdAndNim(period.getId(), normalizedNim)) {
            throw new ConflictException("NIM anggota sudah terdaftar pada periode kabinet ini.");
        }

        MemberStatus initialStatus = request.getStatus() != null ? request.getStatus() : MemberStatus.AKTIF;

        Member member = Member.builder()
                .cabinetPeriod(period)
                .division(division)
                .fullName(request.getFullName().trim())
                .nim(normalizedNim)
                .roleTitle(request.getRoleTitle().trim())
                .batchYear(request.getBatchYear().trim())
                .joinDate(request.getJoinDate())
                .status(initialStatus)
                .email(StringUtils.hasText(request.getEmail()) ? request.getEmail().trim() : null)
                .phone(StringUtils.hasText(request.getPhone()) ? request.getPhone().trim() : null)
                .build();

        Member saved = memberRepository.save(member);

        recordStatusHistory(saved, null, initialStatus, "Pendaftaran awal anggota.", principal);

        auditLogService.log(
                period,
                AccessAuditAction.CREATE,
                principal,
                "MEMBER:" + saved.getId(),
                "Menambahkan anggota '" + saved.getFullName() + "' (NIM: " + saved.getNim() + ") ke divisi '" + division.getName() + "'."
        );
        return toResponse(saved);
    }

    @Transactional
    public MemberResponse update(Long id, MemberRequest request, UserPrincipal principal) {
        Member member = memberRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Anggota tidak ditemukan."));

        periodAccess.requireWritePeriod(member.getCabinetPeriod().getId(), principal);
        if (!member.getCabinetPeriod().getId().equals(request.getCabinetPeriodId())) {
            periodAccess.requireWritePeriod(request.getCabinetPeriodId(), principal);
        }

        CabinetPeriod targetPeriod = cabinetPeriodRepository.findById(request.getCabinetPeriodId())
                .orElseThrow(() -> new ResourceNotFoundException("Periode kabinet tidak ditemukan."));

        Division division = divisionRepository.findById(request.getDivisionId())
                .orElseThrow(() -> new ResourceNotFoundException("Divisi tidak ditemukan."));

        if (!division.getCabinetPeriod().getId().equals(targetPeriod.getId())) {
            throw new BusinessValidationException("Divisi yang dipilih tidak berada pada periode kabinet yang sama.");
        }

        String normalizedNim = request.getNim().trim();
        if (memberRepository.existsByCabinetPeriodIdAndNimAndIdNot(targetPeriod.getId(), normalizedNim, id)) {
            throw new ConflictException("NIM anggota sudah terdaftar pada periode kabinet ini.");
        }

        MemberStatus previousStatus = member.getStatus();
        MemberStatus newStatus = request.getStatus() != null ? request.getStatus() : previousStatus;

        member.setCabinetPeriod(targetPeriod);
        member.setDivision(division);
        member.setFullName(request.getFullName().trim());
        member.setNim(normalizedNim);
        member.setRoleTitle(request.getRoleTitle().trim());
        member.setBatchYear(request.getBatchYear().trim());
        member.setJoinDate(request.getJoinDate());
        member.setStatus(newStatus);
        member.setEmail(StringUtils.hasText(request.getEmail()) ? request.getEmail().trim() : null);
        member.setPhone(StringUtils.hasText(request.getPhone()) ? request.getPhone().trim() : null);

        Member saved = memberRepository.save(member);

        if (previousStatus != newStatus) {
            recordStatusHistory(saved, previousStatus, newStatus, "Perubahan status melalui pembaruan data anggota.", principal);
        }

        auditLogService.log(
                targetPeriod,
                AccessAuditAction.UPDATE,
                principal,
                "MEMBER:" + saved.getId(),
                "Memperbarui data anggota '" + saved.getFullName() + "' (NIM: " + saved.getNim() + ")."
        );
        return toResponse(saved);
    }

    @Transactional
    public MemberResponse updateStatus(Long id, MemberStatusUpdateRequest request, UserPrincipal principal) {
        Member member = memberRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Anggota tidak ditemukan."));

        periodAccess.requireWritePeriod(member.getCabinetPeriod().getId(), principal);

        MemberStatus previousStatus = member.getStatus();
        MemberStatus newStatus = request.getStatus();
        if (previousStatus == newStatus) {
            throw new BusinessValidationException("Status anggota sudah berada pada status " + newStatus + ".");
        }

        member.setStatus(newStatus);
        Member saved = memberRepository.save(member);

        recordStatusHistory(saved, previousStatus, newStatus, request.getReason(), principal);

        auditLogService.log(
                saved.getCabinetPeriod(),
                AccessAuditAction.STATUS_CHANGE,
                principal,
                "MEMBER:" + saved.getId(),
                "Mengubah status anggota '" + saved.getFullName() + "' dari " + previousStatus + " menjadi " + newStatus + "."
        );
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<MemberStatusHistoryResponse> getHistory(Long id, UserPrincipal principal) {
        Member member = memberRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Anggota tidak ditemukan."));
        periodAccess.requireReadPeriod(member.getCabinetPeriod().getId(), principal);

        return memberStatusHistoryRepository.findByMemberIdOrderByChangedAtDesc(id).stream()
                .map(this::toHistoryResponse)
                .toList();
    }

    private void recordStatusHistory(
            Member member,
            MemberStatus previousStatus,
            MemberStatus newStatus,
            String reason,
            UserPrincipal principal
    ) {
        User actor = principal != null ? userRepository.findById(principal.getId()).orElse(null) : null;
        MemberStatusHistory history = MemberStatusHistory.builder()
                .member(member)
                .previousStatus(previousStatus)
                .newStatus(newStatus)
                .reason(StringUtils.hasText(reason) ? reason.trim() : null)
                .changedBy(actor)
                .build();
        memberStatusHistoryRepository.save(history);
    }

    private MemberResponse toResponse(Member member) {
        return MemberResponse.builder()
                .id(member.getId())
                .cabinetPeriodId(member.getCabinetPeriod().getId())
                .cabinetPeriodName(member.getCabinetPeriod().getName())
                .divisionId(member.getDivision().getId())
                .divisionName(member.getDivision().getName())
                .fullName(member.getFullName())
                .nim(member.getNim())
                .roleTitle(member.getRoleTitle())
                .batchYear(member.getBatchYear())
                .joinDate(member.getJoinDate())
                .status(member.getStatus())
                .email(member.getEmail())
                .phone(member.getPhone())
                .createdAt(member.getCreatedAt())
                .updatedAt(member.getUpdatedAt())
                .build();
    }

    private MemberStatusHistoryResponse toHistoryResponse(MemberStatusHistory history) {
        User changedBy = history.getChangedBy();
        return MemberStatusHistoryResponse.builder()
                .id(history.getId())
                .memberId(history.getMember().getId())
                .memberName(history.getMember().getFullName())
                .previousStatus(history.getPreviousStatus())
                .newStatus(history.getNewStatus())
                .reason(history.getReason())
                .changedByUserId(changedBy != null ? changedBy.getId() : null)
                .changedByName(changedBy != null ? changedBy.getFullName() : null)
                .changedAt(history.getChangedAt())
                .build();
    }
}
