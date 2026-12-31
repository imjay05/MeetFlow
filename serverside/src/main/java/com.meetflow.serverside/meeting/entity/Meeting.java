package com.meetflow.serverside.meeting.entity;

import com.meetflow.serverside.common.enums.EventMode;
import com.meetflow.serverside.common.enums.EventStatus;
import com.meetflow.serverside.user.entity.User;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.Check;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;

@Entity
@Table(name = "meetings", indexes = {
        @Index(name = "idx_meetings_host_start", columnList = "host_id, start_time"),
        @Index(name = "idx_meetings_host_status", columnList = "host_id, status")})
@Check(constraints = "end_time > start_time")
@Getter
@Setter
@NoArgsConstructor
public class Meeting {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "host_id")
    private User host;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(length = 2000)
    private String description;

    @Column(length = 4000)
    private String agenda;

    @Column(name = "start_time", nullable = false)
    private Instant startTime;

    @Column(name = "end_time", nullable = false)
    private Instant endTime;

    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 10)
    private EventMode mode;

    @Column(length = 500)
    private String meetingLink;

    @Column(length = 300)
    private String location;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 15)
    private EventStatus status = EventStatus.SCHEDULED;

    @Column(nullable = false)
    private int scheduleVersion = 0;

    @Column(columnDefinition = "text")
    private String summary;

    @Column(columnDefinition = "text")
    private String discussionPoints;

    @Column(columnDefinition = "text")
    private String decisions;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(nullable = false)
    private Instant updatedAt;
}
