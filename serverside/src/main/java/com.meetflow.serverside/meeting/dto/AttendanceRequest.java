package com.meetflow.serverside.meeting.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record AttendanceRequest(@NotEmpty @Valid List<AttendanceItem> records) {

}
