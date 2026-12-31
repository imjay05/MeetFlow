package com.meetflow.serverside.meeting.dto;

import com.meetflow.serverside.meeting.entity.AttendanceStatus;
import jakarta.validation.constraints.NotNull;

public record AttendanceItem(@NotNull Long participantId,
                             @NotNull AttendanceStatus status) {

}
