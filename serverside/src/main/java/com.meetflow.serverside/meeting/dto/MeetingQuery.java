package com.meetflow.serverside.meeting.dto;

import com.meetflow.serverside.common.enums.EventMode;
import com.meetflow.serverside.common.enums.EventStatus;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

public record MeetingQuery(String q,
                           EventStatus status, EventMode mode,
                           @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
                           @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
                           Integer page,
                           Integer size,
                           String sortBy,
                           String direction) {

}
