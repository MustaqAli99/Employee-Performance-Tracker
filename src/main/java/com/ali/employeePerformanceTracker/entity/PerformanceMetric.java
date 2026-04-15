package com.ali.employeePerformanceTracker.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "performance_metrics")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PerformanceMetric {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long metricId;

    // Strict 1-to-1 mapping. One User = One Scorecard.
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(columnDefinition = "integer default 0")
    private Integer tasksCompleted = 0;

    @Column(columnDefinition = "integer default 0")
    private Integer tasksPending = 0;

    @Column(columnDefinition = "double default 0.0")
    private Double avgCompletionTime = 0.0;

    @Column(columnDefinition = "double default 0.0")
    private Double score = 0.0;
}