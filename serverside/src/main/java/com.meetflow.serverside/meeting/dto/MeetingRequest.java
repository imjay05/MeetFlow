package com.meetflow.serverside.meeting.dto;

import com.meetflow.serverside.common.enums.EventMode;
import jakarta.validation.constraints.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;


public record MeetingRequest(
        @NotBlank @Size(max = 200) String title,
        @Size(max = 2000) String description,
        @Size(max = 4000) String agenda,
        @NotNull LocalDate date,
        @NotNull LocalTime startTime,
        @NotNull LocalTime endTime,
        @Size(max = 60) String timezone,
        @NotNull EventMode mode,
        @Size(max = 500) String meetingLink,
        @Size(max = 300) String location,
        @Size(max = 100) List<@NotBlank @Email @Size(max = 255) String> participantEmails) {

}
