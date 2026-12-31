package com.meetflow.serverside.meeting.dto;

import com.meetflow.serverside.common.enums.EventMode;
import com.meetflow.serverside.common.enums.EventStatus;

import java.time.Instant;

public record MeetingListItem(Long id,
                              String title,
                              Instant startTime,
                              Instant endTime,
                              EventMode mode,
                              EventStatus status,
                              long participantCount,
                              String hostEmail) {

}