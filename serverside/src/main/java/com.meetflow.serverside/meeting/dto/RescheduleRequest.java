package com.meetflow.serverside.meeting.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.time.LocalTime;

public record RescheduleRequest(@NotNull LocalDate date,
                                @NotNull LocalTime startTime,
                                @NotNull LocalTime endTime,
                                @Size(max = 60) String timezone) {

}
