package com.immapa.management.service;

import com.immapa.management.dto.aspiration.*;
import com.immapa.management.dto.common.PagedResponse;
import com.immapa.management.entity.Aspiration;
import com.immapa.management.entity.AspirationForm;
import com.immapa.management.entity.AspirationStatusHistory;
import com.immapa.management.entity.CabinetPeriod;
import com.immapa.management.entity.Division;
import com.immapa.management.entity.Member;
import com.immapa.management.entity.User;
import com.immapa.management.enums.AccessAuditAction;
import com.immapa.management.enums.AspirationCategory;
import com.immapa.management.enums.AspirationFormStatus;
import com.immapa.management.enums.AspirationStatus;
import com.immapa.management.exception.BusinessValidationException;
import com.immapa.management.exception.ResourceNotFoundException;
import com.immapa.management.repository.AspirationFormRepository;
import com.immapa.management.repository.AspirationRepository;
import com.immapa.management.repository.AspirationStatusHistoryRepository;
import com.immapa.management.repository.CabinetPeriodRepository;
import com.immapa.management.repository.DivisionRepository;
import com.immapa.management.repository.MemberRepository;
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
import org.springframework.web.util.HtmlUtils;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AspirationService {

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private final AspirationFormRepository aspirationFormRepository;
    private final AspirationRepository aspirationRepository;
    private final AspirationStatusHistoryRepository aspirationStatusHistoryRepository;
    private final CabinetPeriodRepository cabinetPeriodRepository;
    private final DivisionRepository divisionRepository;
    private final MemberRepository memberRepository;
    private final UserRepository userRepository;
    private final PeriodAccessAuthorizationService periodAccess;
    private final AuditLogService auditLogService;
    private final PublicRateLimiterService publicRateLimiterService;

    @Transactional(readOnly = true)
    public PagedResponse<AspirationFormResponse> getForms(
            Long cabinetPeriodId,
            AspirationFormStatus status,
            String search,
            Pageable pageable,
            UserPrincipal principal
    ) {
        List<Long> readablePeriodIds = periodAccess.resolveReadablePeriodIds(cabinetPeriodId, principal);
        if (readablePeriodIds.isEmpty()) {
            return PagedResponse.from(Page.empty(pageable));
        }

        Specification<AspirationForm> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(root.get("cabinetPeriod").get("id").in(readablePeriodIds));

            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            if (StringUtils.hasText(search)) {
                String pattern = "%" + search.trim().toLowerCase() + "%";
                predicates.add(cb.like(cb.lower(root.get("title")), pattern));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        Page<AspirationFormResponse> page = aspirationFormRepository.findAll(spec, pageable)
                .map(this::toFormResponse);
        return PagedResponse.from(page);
    }

    @Transactional
    public AspirationFormResponse createForm(AspirationFormRequest request, UserPrincipal principal) {
        periodAccess.requireWritePeriod(request.getCabinetPeriodId(), principal);

        CabinetPeriod period = cabinetPeriodRepository.findById(request.getCabinetPeriodId())
                .orElseThrow(() -> new ResourceNotFoundException("Periode kabinet tidak ditemukan."));

        User creator = userRepository.findById(principal.getId()).orElse(null);

        AspirationForm form = AspirationForm.builder()
                .cabinetPeriod(period)
                .title(request.getTitle().trim())
                .description(request.getDescription())
                .publicToken(generateUniqueToken())
                .status(request.getStatus() != null ? request.getStatus() : AspirationFormStatus.OPEN)
                .allowAnonymous(request.getAllowAnonymous() != null ? request.getAllowAnonymous() : true)
                .createdBy(creator)
                .build();

        AspirationForm saved = aspirationFormRepository.save(form);
        auditLogService.log(
                period,
                AccessAuditAction.CREATE,
                principal,
                "ASPIRATION_FORM:" + saved.getId(),
                "Membuat formulir aspirasi '" + saved.getTitle() + "'."
        );
        return toFormResponse(saved);
    }

    @Transactional
    public AspirationFormResponse updateForm(Long id, AspirationFormRequest request, UserPrincipal principal) {
        AspirationForm form = aspirationFormRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Formulir aspirasi tidak ditemukan."));

        periodAccess.requireWritePeriod(form.getCabinetPeriod().getId(), principal);
        if (!form.getCabinetPeriod().getId().equals(request.getCabinetPeriodId())) {
            periodAccess.requireWritePeriod(request.getCabinetPeriodId(), principal);
        }

        CabinetPeriod targetPeriod = cabinetPeriodRepository.findById(request.getCabinetPeriodId())
                .orElseThrow(() -> new ResourceNotFoundException("Periode kabinet tidak ditemukan."));

        form.setCabinetPeriod(targetPeriod);
        form.setTitle(request.getTitle().trim());
        form.setDescription(request.getDescription());
        if (request.getStatus() != null) {
            form.setStatus(request.getStatus());
        }
        if (request.getAllowAnonymous() != null) {
            form.setAllowAnonymous(request.getAllowAnonymous());
        }

        AspirationForm saved = aspirationFormRepository.save(form);
        auditLogService.log(
                targetPeriod,
                AccessAuditAction.UPDATE,
                principal,
                "ASPIRATION_FORM:" + saved.getId(),
                "Memperbarui formulir aspirasi '" + saved.getTitle() + "'."
        );
        return toFormResponse(saved);
    }

    @Transactional
    public AspirationFormResponse updateFormStatus(Long id, AspirationFormStatusRequest request, UserPrincipal principal) {
        AspirationForm form = aspirationFormRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Formulir aspirasi tidak ditemukan."));

        periodAccess.requireWritePeriod(form.getCabinetPeriod().getId(), principal);

        AspirationFormStatus previousStatus = form.getStatus();
        form.setStatus(request.getStatus());
        AspirationForm saved = aspirationFormRepository.save(form);

        auditLogService.log(
                saved.getCabinetPeriod(),
                AccessAuditAction.STATUS_CHANGE,
                principal,
                "ASPIRATION_FORM:" + saved.getId(),
                "Mengubah status formulir aspirasi '" + saved.getTitle() + "' dari " + previousStatus + " menjadi " + saved.getStatus() + "."
        );
        return toFormResponse(saved);
    }

    @Transactional(readOnly = true)
    public PagedResponse<AspirationResponse> getFormResponses(Long formId, Pageable pageable, UserPrincipal principal) {
        AspirationForm form = aspirationFormRepository.findById(formId)
                .orElseThrow(() -> new ResourceNotFoundException("Formulir aspirasi tidak ditemukan."));
        periodAccess.requireReadPeriod(form.getCabinetPeriod().getId(), principal);

        Page<AspirationResponse> page = aspirationRepository.findByAspirationFormIdOrderBySubmittedAtDesc(formId, pageable)
                .map(this::toAspirationResponse);
        return PagedResponse.from(page);
    }

    @Transactional(readOnly = true)
    public PagedResponse<AspirationResponse> getAspirations(
            Long cabinetPeriodId,
            AspirationCategory category,
            AspirationStatus status,
            String search,
            Pageable pageable,
            UserPrincipal principal
    ) {
        List<Long> readablePeriodIds = periodAccess.resolveReadablePeriodIds(cabinetPeriodId, principal);
        if (readablePeriodIds.isEmpty()) {
            return PagedResponse.from(Page.empty(pageable));
        }

        Specification<Aspiration> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(root.get("cabinetPeriod").get("id").in(readablePeriodIds));

            if (category != null) {
                predicates.add(cb.equal(root.get("category"), category));
            }
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            if (StringUtils.hasText(search)) {
                String pattern = "%" + search.trim().toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("title")), pattern),
                        cb.like(cb.lower(root.get("body")), pattern)
                ));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        Page<AspirationResponse> page = aspirationRepository.findAll(spec, pageable)
                .map(this::toAspirationResponse);
        return PagedResponse.from(page);
    }

    @Transactional
    public AspirationResponse updateAspirationStatus(Long id, AspirationStatusUpdateRequest request, UserPrincipal principal) {
        Aspiration aspiration = aspirationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Aspirasi tidak ditemukan."));

        periodAccess.requireWritePeriod(aspiration.getCabinetPeriod().getId(), principal);

        AspirationStatus previousStatus = aspiration.getStatus();
        aspiration.setStatus(request.getStatus());
        Aspiration saved = aspirationRepository.save(aspiration);

        User actor = userRepository.findById(principal.getId()).orElse(null);
        AspirationStatusHistory history = AspirationStatusHistory.builder()
                .aspiration(saved)
                .previousStatus(previousStatus)
                .newStatus(saved.getStatus())
                .internalNote(request.getInternalNote())
                .changedBy(actor)
                .build();
        aspirationStatusHistoryRepository.save(history);

        auditLogService.log(
                saved.getCabinetPeriod(),
                AccessAuditAction.STATUS_CHANGE,
                principal,
                "ASPIRATION:" + saved.getId(),
                "Mengubah status aspirasi #" + saved.getId() + " dari " + previousStatus + " menjadi " + saved.getStatus() + "."
        );
        return toAspirationResponse(saved);
    }

    @Transactional(readOnly = true)
    public PublicAspirationFormResponse getPublicForm(String token) {
        AspirationForm form = aspirationFormRepository.findByPublicToken(token)
                .orElseThrow(() -> new ResourceNotFoundException("Formulir aspirasi tidak ditemukan."));

        if (form.getStatus() != AspirationFormStatus.OPEN) {
            throw new BusinessValidationException("Formulir aspirasi ini sudah ditutup.");
        }

        List<PublicAspirationFormResponse.DivisionOption> divisions = divisionRepository
                .findByCabinetPeriodIdAndActiveTrue(form.getCabinetPeriod().getId()).stream()
                .map(d -> PublicAspirationFormResponse.DivisionOption.builder()
                        .id(d.getId())
                        .name(d.getName())
                        .build())
                .toList();

        return PublicAspirationFormResponse.builder()
                .title(form.getTitle())
                .description(form.getDescription())
                .cabinetPeriodName(form.getCabinetPeriod().getName())
                .status(form.getStatus())
                .allowAnonymous(form.getAllowAnonymous())
                .divisions(divisions)
                .build();
    }

    @Transactional
    public AspirationResponse submitPublicAspiration(String token, PublicAspirationSubmitRequest request) {
        publicRateLimiterService.checkAllowed(token);

        AspirationForm form = aspirationFormRepository.findByPublicToken(token)
                .orElseThrow(() -> new ResourceNotFoundException("Formulir aspirasi tidak ditemukan."));

        if (form.getStatus() != AspirationFormStatus.OPEN) {
            throw new BusinessValidationException("Formulir aspirasi ini sudah ditutup dan tidak menerima pengiriman baru.");
        }

        boolean anonymous = request.getIsAnonymous() == null || request.getIsAnonymous();
        if (anonymous && !Boolean.TRUE.equals(form.getAllowAnonymous())) {
            throw new BusinessValidationException("Formulir ini mewajibkan identitas pengirim.");
        }

        Division division = null;
        if (request.getDivisionId() != null) {
            division = divisionRepository.findById(request.getDivisionId())
                    .orElseThrow(() -> new ResourceNotFoundException("Divisi tidak ditemukan."));
            if (!division.getCabinetPeriod().getId().equals(form.getCabinetPeriod().getId())) {
                throw new BusinessValidationException("Divisi tidak sesuai dengan periode kabinet formulir.");
            }
        }

        // Strict privacy rule: when ANONYMOUS, member_id and sender_name MUST be NULL
        Member member = null;
        String senderName = null;
        if (!anonymous) {
            if (request.getMemberId() != null) {
                member = memberRepository.findById(request.getMemberId())
                        .orElseThrow(() -> new ResourceNotFoundException("Anggota tidak ditemukan."));
                if (!member.getCabinetPeriod().getId().equals(form.getCabinetPeriod().getId())) {
                    throw new BusinessValidationException("Anggota tidak sesuai dengan periode kabinet formulir.");
                }
                senderName = member.getFullName();
            } else if (StringUtils.hasText(request.getSenderName())) {
                senderName = sanitizeText(request.getSenderName());
            }
        }

        Aspiration aspiration = Aspiration.builder()
                .cabinetPeriod(form.getCabinetPeriod())
                .aspirationForm(form)
                .isAnonymous(anonymous)
                .senderName(senderName)
                .member(member)
                .division(division)
                .category(request.getCategory())
                .title(sanitizeText(request.getTitle()))
                .body(sanitizeText(request.getBody()))
                .suggestion(StringUtils.hasText(request.getSuggestion()) ? sanitizeText(request.getSuggestion()) : null)
                .status(AspirationStatus.BARU_MASUK)
                .build();

        Aspiration saved = aspirationRepository.save(aspiration);
        return toAspirationResponse(saved);
    }

    private String sanitizeText(String input) {
        if (input == null) {
            return null;
        }
        String trimmed = input.trim().replaceAll("[\\p{Cntrl}&&[^\r\n\t]]", "");
        return HtmlUtils.htmlEscape(trimmed);
    }

    private String generateUniqueToken() {
        byte[] bytes = new byte[24];
        String token;
        do {
            SECURE_RANDOM.nextBytes(bytes);
            token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        } while (aspirationFormRepository.existsByPublicToken(token));
        return token;
    }

    private AspirationFormResponse toFormResponse(AspirationForm form) {
        User creator = form.getCreatedBy();
        return AspirationFormResponse.builder()
                .id(form.getId())
                .cabinetPeriodId(form.getCabinetPeriod().getId())
                .cabinetPeriodName(form.getCabinetPeriod().getName())
                .title(form.getTitle())
                .description(form.getDescription())
                .publicToken(form.getPublicToken())
                .status(form.getStatus())
                .allowAnonymous(form.getAllowAnonymous())
                .responseCount(aspirationRepository.countByAspirationFormId(form.getId()))
                .createdByUserId(creator != null ? creator.getId() : null)
                .createdByName(creator != null ? creator.getFullName() : null)
                .createdAt(form.getCreatedAt())
                .updatedAt(form.getUpdatedAt())
                .build();
    }

    private AspirationResponse toAspirationResponse(Aspiration aspiration) {
        boolean anonymous = Boolean.TRUE.equals(aspiration.getIsAnonymous());
        return AspirationResponse.builder()
                .id(aspiration.getId())
                .cabinetPeriodId(aspiration.getCabinetPeriod().getId())
                .cabinetPeriodName(aspiration.getCabinetPeriod().getName())
                .aspirationFormId(aspiration.getAspirationForm() != null ? aspiration.getAspirationForm().getId() : null)
                .aspirationFormTitle(aspiration.getAspirationForm() != null ? aspiration.getAspirationForm().getTitle() : null)
                .isAnonymous(anonymous)
                .senderName(anonymous ? null : aspiration.getSenderName())
                .memberId(anonymous || aspiration.getMember() == null ? null : aspiration.getMember().getId())
                .divisionId(aspiration.getDivision() != null ? aspiration.getDivision().getId() : null)
                .divisionName(aspiration.getDivision() != null ? aspiration.getDivision().getName() : null)
                .category(aspiration.getCategory())
                .title(aspiration.getTitle())
                .body(aspiration.getBody())
                .suggestion(aspiration.getSuggestion())
                .status(aspiration.getStatus())
                .submittedAt(aspiration.getSubmittedAt())
                .updatedAt(aspiration.getUpdatedAt())
                .build();
    }
}
