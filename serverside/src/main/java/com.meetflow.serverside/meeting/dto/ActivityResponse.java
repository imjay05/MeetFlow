package com.meetflow.serverside.meeting.dto;

import com.meetflow.serverside.meeting.entity.ActivityType;

import java.time.Instant;

public record ActivityResponse(Long id,
                               ActivityType type,
                               String details,
                               Instant createdAt) {

}