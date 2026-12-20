package com.immapa.management.service;

import com.immapa.management.dto.common.PagedResponse;
import com.immapa.management.dto.workprogram.*;
import com.immapa.management.entity.CabinetPeriod;
import com.immapa.management.entity.Division;
import com.immapa.management.entity.Member;
import com.immapa.management.entity.WorkProgram;
import com.immapa.management.entity.WorkProgramMember;
import com.immapa.management.enums.AccessAuditAction;
import com.immapa.management.enums.WorkProgramStatus;
import com.immapa.management.exception.BusinessValidationException;
import com.immapa.management.exception.ConflictException;
import com.immapa.management.exception.ResourceNotFoundException;
import com.immapa.management.repository.CabinetPeriodRepository;
import com.immapa.management.repository.DivisionRepository;
import com.immapa.management.repository.MemberRepository;
import com.immapa.management.repository.WorkProgramMemberRepository;
import com.immapa.management.repository.WorkProgramRepository;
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
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class WorkProgramService {

    private final WorkProgramRepository workProgramRepository;
    private final WorkProgramMemberRepository workProgramMemberRepository;
    private final CabinetPeriodRepository cabinetPeriodRepository;
    private final DivisionRepository divisionRepository;
    private final MemberRepository memberRepository;
    private final PeriodAccessAuthorizationService periodAccess;
    private final AuditLogService auditLogService;

    @Transactional(readOnly = true)
    public PagedResponse<WorkProgramResponse> getAll(
            Long cabinetPeriodId,
            Long divisionId,
            WorkProgramStatus status,
            String search,
            Pageable pageable,
            UserPrincipal principal
    ) {
        List<Long> readablePeriodIds = periodAccess.resolveReadablePeriodIds(cabinetPeriodId, principal);
        if (readablePeriodIds.isEmpty()) {
            return PagedResponse.from(Page.empty(pageable));
        }

        Specification<WorkProgram> spec = (root, query, cb) -> {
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
                        cb.like(cb.lower(root.get("name")), pattern),
                        cb.like(cb.lower(root.get("leadName")), pattern),
                        cb.like(cb.lower(root.get("location")), pattern)
                ));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        Page<WorkProgramResponse> page = workProgramRepository.findAll(spec, pageable)
                .map(wp -> toResponse(wp, false));
        return PagedResponse.from(page);
    }

    @Transactional(readOnly = true)
    public WorkProgramResponse getById(Long id, UserPrincipal principal) {
        WorkProgram wp = findWorkProgram(id);
        periodAccess.requireReadPeriod(wp.getCabinetPeriod().getId(), principal);
        return toResponse(wp, true);
    }

    @Transactional
    public WorkProgramResponse create(WorkProgramRequest request, UserPrincipal principal) {
        periodAccess.requireWritePeriod(request.getCabinetPeriodId(), principal);

        CabinetPeriod period = cabinetPeriodRepository.findById(request.getCabinetPeriodId())
                .orElseThrow(() -> new ResourceNotFoundException("Periode kabinet tidak ditemukan."));

        Division division = divisionRepository.findById(request.getDivisionId())
                .orElseThrow(() -> new ResourceNotFoundException("Divisi tidak ditemukan."));
        validateSamePeriod(period.getId(), division.getCabinetPeriod().getId(), "Divisi");

        Member leadMember = resolveLeadMember(request.getLeadMemberId(), period.getId());

        WorkProgram wp = WorkProgram.builder()
                .cabinetPeriod(period)
                .division(division)
                .name(request.getName().trim())
                .leadName(request.getLeadName().trim())
                .leadMember(leadMember)
                .scheduledDate(request.getScheduledDate())
                .scheduledTime(request.getScheduledTime())
                .location(request.getLocation().trim())
                .description(request.getDescription())
                .status(request.getStatus() != null ? request.getStatus() : WorkProgramStatus.PERENCANAAN)
                .build();

        WorkProgram saved = workProgramRepository.save(wp);

        if (request.getMembers() != null && !request.getMembers().isEmpty()) {
            Set<Long> seenMemberIds = new HashSet<>();
            for (WorkProgramMemberRequest memberReq : request.getMembers()) {
                if (!seenMemberIds.add(memberReq.getMemberId())) {
                    throw new ConflictException("Anggota duplikat pada daftar panitia program kerja.");
                }
                Member member = memberRepository.findById(memberReq.getMemberId())
                        .orElseThrow(() -> new ResourceNotFoundException("Anggota tidak ditemukan."));
                validateSamePeriod(period.getId(), member.getCabinetPeriod().getId(), "Anggota");

                WorkProgramMember wpm = WorkProgramMember.builder()
                        .workProgram(saved)
                        .member(member)
                        .taskRole(memberReq.getTaskRole().trim())
                        .taskDescription(memberReq.getTaskDescription())
                        .build();
                workProgramMemberRepository.save(wpm);
            }
        }

        auditLogService.log(
                period,
                AccessAuditAction.CREATE,
                principal,
                "WORK_PROGRAM:" + saved.getId(),
                "Membuat program kerja '" + saved.getName() + "' pada divisi '" + division.getName() + "'."
        );
        return toResponse(saved, true);
    }

    @Transactional
    public WorkProgramResponse update(Long id, WorkProgramRequest request, UserPrincipal principal) {
        WorkProgram wp = findWorkProgram(id);
        periodAccess.requireWritePeriod(wp.getCabinetPeriod().getId(), principal);
        if (!wp.getCabinetPeriod().getId().equals(request.getCabinetPeriodId())) {
            periodAccess.requireWritePeriod(request.getCabinetPeriodId(), principal);
        }

        CabinetPeriod targetPeriod = cabinetPeriodRepository.findById(request.getCabinetPeriodId())
                .orElseThrow(() -> new ResourceNotFoundException("Periode kabinet tidak ditemukan."));

        Division division = divisionRepository.findById(request.getDivisionId())
                .orElseThrow(() -> new ResourceNotFoundException("Divisi tidak ditemukan."));
        validateSamePeriod(targetPeriod.getId(), division.getCabinetPeriod().getId(), "Divisi");

        Member leadMember = resolveLeadMember(request.getLeadMemberId(), targetPeriod.getId());

        wp.setCabinetPeriod(targetPeriod);
        wp.setDivision(division);
        wp.setName(request.getName().trim());
        wp.setLeadName(request.getLeadName().trim());
        wp.setLeadMember(leadMember);
        wp.setScheduledDate(request.getScheduledDate());
        wp.setScheduledTime(request.getScheduledTime());
        wp.setLocation(request.getLocation().trim());
        wp.setDescription(request.getDescription());
        if (request.getStatus() != null) {
            wp.setStatus(request.getStatus());
        }

        WorkProgram saved = workProgramRepository.save(wp);
        auditLogService.log(
                targetPeriod,
                AccessAuditAction.UPDATE,
                principal,
                "WORK_PROGRAM:" + saved.getId(),
                "Memperbarui program kerja '" + saved.getName() + "'."
        );
        return toResponse(saved, true);
    }

    @Transactional
    public WorkProgramResponse updateStatus(Long id, WorkProgramStatusUpdateRequest request, UserPrincipal principal) {
        WorkProgram wp = findWorkProgram(id);
        periodAccess.requireWritePeriod(wp.getCabinetPeriod().getId(), principal);

        WorkProgramStatus previousStatus = wp.getStatus();
        wp.setStatus(request.getStatus());
        WorkProgram saved = workProgramRepository.save(wp);

        auditLogService.log(
                saved.getCabinetPeriod(),
                AccessAuditAction.STATUS_CHANGE,
                principal,
                "WORK_PROGRAM:" + saved.getId(),
                "Mengubah status program kerja '" + saved.getName() + "' dari " + previousStatus + " menjadi " + saved.getStatus() + "."
        );
        return toResponse(saved, true);
    }

    @Transactional(readOnly = true)
    public List<WorkProgramMemberResponse> getMembers(Long workProgramId, UserPrincipal principal) {
        WorkProgram wp = findWorkProgram(workProgramId);
        periodAccess.requireReadPeriod(wp.getCabinetPeriod().getId(), principal);

        return workProgramMemberRepository.findByWorkProgramId(workProgramId).stream()
                .map(this::toMemberResponse)
                .toList();
    }

    @Transactional
    public WorkProgramMemberResponse addMember(Long workProgramId, WorkProgramMemberRequest request, UserPrincipal principal) {
        WorkProgram wp = findWorkProgram(workProgramId);
        periodAccess.requireWritePeriod(wp.getCabinetPeriod().getId(), principal);

        if (workProgramMemberRepository.existsByWorkProgramIdAndMemberId(workProgramId, request.getMemberId())) {
            throw new ConflictException("Anggota sudah terdaftar dalam program kerja ini.");
        }

        Member member = memberRepository.findById(request.getMemberId())
                .orElseThrow(() -> new ResourceNotFoundException("Anggota tidak ditemukan."));
        validateSamePeriod(wp.getCabinetPeriod().getId(), member.getCabinetPeriod().getId(), "Anggota");

        WorkProgramMember wpm = WorkProgramMember.builder()
                .workProgram(wp)
                .member(member)
                .taskRole(request.getTaskRole().trim())
                .taskDescription(request.getTaskDescription())
                .build();

        WorkProgramMember saved = workProgramMemberRepository.save(wpm);
        auditLogService.log(
                wp.getCabinetPeriod(),
                AccessAuditAction.CREATE,
                principal,
                "WORK_PROGRAM_MEMBER:" + saved.getId(),
                "Menambahkan anggota '" + member.getFullName() + "' ke program kerja '" + wp.getName() + "' sebagai '" + saved.getTaskRole() + "'."
        );
        return toMemberResponse(saved);
    }

    @Transactional
    public WorkProgramMemberResponse updateMember(
            Long workProgramId,
            Long memberId,
            WorkProgramMemberRequest request,
            UserPrincipal principal
    ) {
        WorkProgram wp = findWorkProgram(workProgramId);
        periodAccess.requireWritePeriod(wp.getCabinetPeriod().getId(), principal);

        WorkProgramMember wpm = workProgramMemberRepository.findByWorkProgramIdAndMemberId(workProgramId, memberId)
                .orElseThrow(() -> new ResourceNotFoundException("Anggota tidak ditemukan pada program kerja ini."));

        wpm.setTaskRole(request.getTaskRole().trim());
        wpm.setTaskDescription(request.getTaskDescription());
        WorkProgramMember saved = workProgramMemberRepository.save(wpm);

        auditLogService.log(
                wp.getCabinetPeriod(),
                AccessAuditAction.UPDATE,
                principal,
                "WORK_PROGRAM_MEMBER:" + saved.getId(),
                "Memperbarui tugas anggota '" + saved.getMember().getFullName() + "' pada program kerja '" + wp.getName() + "'."
        );
        return toMemberResponse(saved);
    }

    @Transactional
    public void removeMember(Long workProgramId, Long memberId, UserPrincipal principal) {
        WorkProgram wp = findWorkProgram(workProgramId);
        periodAccess.requireWritePeriod(wp.getCabinetPeriod().getId(), principal);

        WorkProgramMember wpm = workProgramMemberRepository.findByWorkProgramIdAndMemberId(workProgramId, memberId)
                .orElseThrow(() -> new ResourceNotFoundException("Anggota tidak ditemukan pada program kerja ini."));

        String memberName = wpm.getMember().getFullName();
        workProgramMemberRepository.delete(wpm);

        auditLogService.log(
                wp.getCabinetPeriod(),
                AccessAuditAction.DELETE,
                principal,
                "WORK_PROGRAM_MEMBER:" + workProgramId + ":" + memberId,
                "Menghapus anggota '" + memberName + "' dari program kerja '" + wp.getName() + "'."
        );
    }

    private WorkProgram findWorkProgram(Long id) {
        return workProgramRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Program kerja tidak ditemukan."));
    }

    private Member resolveLeadMember(Long leadMemberId, Long periodId) {
        if (leadMemberId == null) {
            return null;
        }
        Member member = memberRepository.findById(leadMemberId)
                .orElseThrow(() -> new ResourceNotFoundException("Anggota penanggung jawab tidak ditemukan."));
        validateSamePeriod(periodId, member.getCabinetPeriod().getId(), "Anggota penanggung jawab");
        return member;
    }

    private void validateSamePeriod(Long expectedPeriodId, Long actualPeriodId, String label) {
        if (!expectedPeriodId.equals(actualPeriodId)) {
            throw new BusinessValidationException(label + " tidak berada pada periode kabinet yang sama.");
        }
    }

    private WorkProgramResponse toResponse(WorkProgram wp, boolean includeMembers) {
        List<WorkProgramMemberResponse> members = includeMembers
                ? workProgramMemberRepository.findByWorkProgramId(wp.getId()).stream()
                        .map(this::toMemberResponse)
                        .toList()
                : null;

        return WorkProgramResponse.builder()
                .id(wp.getId())
                .cabinetPeriodId(wp.getCabinetPeriod().getId())
                .cabinetPeriodName(wp.getCabinetPeriod().getName())
                .divisionId(wp.getDivision().getId())
                .divisionName(wp.getDivision().getName())
                .name(wp.getName())
                .leadName(wp.getLeadName())
                .leadMemberId(wp.getLeadMember() != null ? wp.getLeadMember().getId() : null)
                .scheduledDate(wp.getScheduledDate())
                .scheduledTime(wp.getScheduledTime())
                .location(wp.getLocation())
                .description(wp.getDescription())
                .status(wp.getStatus())
                .members(members)
                .createdAt(wp.getCreatedAt())
                .updatedAt(wp.getUpdatedAt())
                .build();
    }

    private WorkProgramMemberResponse toMemberResponse(WorkProgramMember wpm) {
        Member member = wpm.getMember();
        return WorkProgramMemberResponse.builder()
                .id(wpm.getId())
                .workProgramId(wpm.getWorkProgram().getId())
                .memberId(member.getId())
                .memberName(member.getFullName())
                .memberNim(member.getNim())
                .divisionName(member.getDivision().getName())
                .taskRole(wpm.getTaskRole())
                .taskDescription(wpm.getTaskDescription())
                .assignedAt(wpm.getAssignedAt())
                .build();
    }
}
