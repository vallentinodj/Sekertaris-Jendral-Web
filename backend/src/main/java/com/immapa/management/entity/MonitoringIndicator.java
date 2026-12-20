package com.immapa.management.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "monitoring_indicators")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MonitoringIndicator {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "code", nullable = false, unique = true, length = 50)
    private String code;

    @Column(name = "name", nullable = false, length = 150)
    private String name;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "max_score", nullable = false)
    @Builder.Default
    private Integer maxScore = 20;

    @Column(name = "order_index", nullable = false)
    private Integer orderIndex;

    @Column(name = "active", nullable = false)
    @Builder.Default
    private Boolean active = true;
}
