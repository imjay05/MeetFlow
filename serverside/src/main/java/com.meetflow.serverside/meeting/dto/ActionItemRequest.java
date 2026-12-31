package com.meetflow.serverside.meeting.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record ActionItemRequest(@NotBlank @Size(max = 500) String description,
                                @Size(max = 255) String assignee,
                                LocalDate dueDate,
                                Boolean completed) {

}
