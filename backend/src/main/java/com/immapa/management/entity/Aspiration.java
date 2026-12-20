package com.immapa.management.entity;

import com.immapa.management.enums.AspirationCategory;
import com.immapa.management.enums.AspirationStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "aspirations")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Aspiration {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cabinet_period_id", nullable = false)
    private CabinetPeriod cabinetPeriod;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "aspiration_form_id")
    private AspirationForm aspirationForm;

    @Column(name = "is_anonymous", nullable = false)
    @Builder.Default
    private Boolean isAnonymous = true;

    @Column(name = "sender_name", length = 150)
    private String senderName;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "member_id")
    private Member member;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "division_id")
    private Division division;

    @Enumerated(EnumType.STRING)
    @Column(name = "category", nullable = false, length = 40)
    private AspirationCategory category;

    @Column(name = "title", nullable = false, length = 200)
    private String title;

    @Column(name = "body", nullable = false, columnDefinition = "TEXT")
    private String body;

    @Column(name = "suggestion", columnDefinition = "TEXT")
    private String suggestion;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    private AspirationStatus status;

    @Column(name = "submitted_at", nullable = false, updatable = false)
    private LocalDateTime submittedAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        this.submittedAt = now;
        this.updatedAt = now;
        if (this.isAnonymous == null) {
            this.isAnonymous = true;
        }
        if (this.status == null) {
            this.status = AspirationStatus.BARU_MASUK;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}
