package com.immapa.management.entity;

import com.immapa.management.enums.AwardQuarter;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "division_assessments")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DivisionAssessment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cabinet_period_id", nullable = false)
    private CabinetPeriod cabinetPeriod;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "division_id", nullable = false)
    private Division division;

    @Enumerated(EnumType.STRING)
    @Column(name = "quarter", nullable = false, length = 10)
    private AwardQuarter quarter;

    @Column(name = "program_monitoring_avg", nullable = false, precision = 5, scale = 2)
    private BigDecimal programMonitoringAvg;

    @Column(name = "member_attendance_avg", nullable = false, precision = 5, scale = 2)
    private BigDecimal memberAttendanceAvg;

    @Column(name = "member_contribution_avg", nullable = false, precision = 5, scale = 2)
    private BigDecimal memberContributionAvg;

    @Column(name = "monitoring_weight", nullable = false, precision = 5, scale = 2)
    private BigDecimal monitoringWeight;

    @Column(name = "attendance_weight", nullable = false, precision = 5, scale = 2)
    private BigDecimal attendanceWeight;

    @Column(name = "contribution_weight", nullable = false, precision = 5, scale = 2)
    private BigDecimal contributionWeight;

    @Column(name = "final_score", nullable = false, precision = 5, scale = 2)
    private BigDecimal finalScore;

    @Column(name = "evaluator_note", columnDefinition = "TEXT")
    private String evaluatorNote;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "evaluated_by_user_id")
    private User evaluatedBy;

    @Column(name = "evaluated_at", nullable = false, updatable = false)
    private LocalDateTime evaluatedAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        if (this.evaluatedAt == null) {
            this.evaluatedAt = now;
        }
        this.updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}
