package com.meetflow.serverside.meeting.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;

@Entity
@Table(name = "meeting_attendance",
        uniqueConstraints = @UniqueConstraint(name = "uk_attendance_participant", columnNames = "participant_id"),
        indexes = @Index(name = "idx_attendance_meeting", columnList = "meeting_id"))
@Getter
@Setter
@NoArgsConstructor
public class MeetingAttendance {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "meeting_id")
    private Meeting meeting;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "participant_id")
    private MeetingParticipant participant;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 15)
    private AttendanceStatus status;

    @UpdateTimestamp
    @Column(nullable = false)
    private Instant markedAt;
}
