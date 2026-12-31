package com.meetflow.serverside.meeting.dto;

import jakarta.validation.constraints.Size;

public record SummaryRequest(@Size(max = 10000) String summary,
                             @Size(max = 10000) String discussionPoints,
                             @Size(max = 10000) String decisions) {

}
