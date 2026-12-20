package com.immapa.management.entity;

import com.immapa.management.enums.AwardQuarter;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "member_evaluations")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MemberEvaluation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cabinet_period_id", nullable = false)
    private CabinetPeriod cabinetPeriod;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "member_id", nullable = false)
    private Member member;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "work_program_id", nullable = false)
    private WorkProgram workProgram;

    @Column(name = "attendance_score", nullable = false)
    private Integer attendanceScore;

    @Column(name = "participation_score", nullable = false)
    private Integer participationScore;

    @Column(name = "responsibility_score", nullable = false)
    private Integer responsibilityScore;

    @Column(name = "contribution_score", nullable = false)
    private Integer contributionScore;

    @Column(name = "final_score", nullable = false, precision = 5, scale = 2)
    private BigDecimal finalScore;

    @Column(name = "evaluator_note", columnDefinition = "TEXT")
    private String evaluatorNote;

    @Enumerated(EnumType.STRING)
    @Column(name = "quarter", nullable = false, length = 10)
    private AwardQuarter quarter;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "evaluated_by_user_id")
    private User evaluatedBy;

    @Column(name = "evaluated_at", nullable = false, updatable = false)
    private LocalDateTime evaluatedAt;

    @PrePersist
    protected void onCreate() {
        if (this.evaluatedAt == null) {
            this.evaluatedAt = LocalDateTime.now();
        }
    }
}
