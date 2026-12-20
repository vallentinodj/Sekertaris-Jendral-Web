package com.immapa.management.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "program_monitoring_scores")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProgramMonitoringScore {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "program_monitoring_id", nullable = false)
    private ProgramMonitoring programMonitoring;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "indicator_id", nullable = false)
    private MonitoringIndicator indicator;

    @Column(name = "score", nullable = false)
    private Integer score;

    @Column(name = "evaluation_note", columnDefinition = "TEXT")
    private String evaluationNote;
}
