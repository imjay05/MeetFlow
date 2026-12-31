package com.meetflow.serverside.meeting.dto;

import java.time.LocalDate;

public record ActionItemResponse(Long id,
                                 String description,
                                 String assignee,
                                 LocalDate dueDate,
                                 boolean completed) {

}
