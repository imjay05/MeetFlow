package com.meetflow.serverside.meeting.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "meeting_participants",
        uniqueConstraints = @UniqueConstraint(name = "uk_participant_meeting_email", columnNames = {"meeting_id", "email"}),
        indexes = @Index(name = "idx_participant_email", columnList = "email"))
@Getter
@Setter
@NoArgsConstructor
public class MeetingParticipant {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "meeting_id")
    private Meeting meeting;

    @Column(nullable = false, length = 255)
    private String email;
}