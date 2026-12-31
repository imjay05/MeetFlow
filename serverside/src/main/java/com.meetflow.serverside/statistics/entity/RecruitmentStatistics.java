package com.meetflow.serverside.statistics.entity;

import com.meetflow.serverside.jobposition.entity.JobPosition;
import com.meetflow.serverside.user.entity.User;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Entity
@Table(name = "recruitment_statistics",
        uniqueConstraints = @UniqueConstraint(name = "uk_stats_bucket",
                                              columnNames = {"host_id", "job_position_id", "stat_date", "metric", "round_name"}),
        indexes = @Index(name = "idx_stats_host_date", columnList = "host_id, stat_date"))
@Getter
@Setter
@NoArgsConstructor
public class RecruitmentStatistics {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "host_id")
    private User host;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "job_position_id")
    private JobPosition jobPosition;

    @Column(name = "stat_date", nullable = false)
    private LocalDate statDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "metric", nullable = false, length = 20)
    private StatMetric metric;

    @Column(name = "round_name", nullable = false, length = 100)
    private String roundName = "";

    @Column(name = "counter", nullable = false)
    private long counter;
}
