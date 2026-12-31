package com.meetflow.serverside.meeting.dto;

import com.meetflow.serverside.common.enums.EventMode;
import com.meetflow.serverside.common.enums.EventStatus;

import java.time.Instant;
import java.util.List;

public record MeetingResponse(Long id,
                              String title,
                              String description,
                              String agenda,
                              Instant startTime,
                              Instant endTime,
                              long durationMinutes,
                              EventMode mode,
                              String meetingLink,
                              String location,
                              EventStatus status,
                              String summary,
                              String discussionPoints,
                              String decisions,
                              List<ParticipantResponse> participants,
                              List<ActionItemResponse> actionItems,
                              Instant createdAt,
                              Instant updatedAt) {

}
