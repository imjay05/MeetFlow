package com.meetflow.serverside.scheduler;

import com.meetflow.serverside.interview.repository.InterviewSessionRepository;
import com.meetflow.serverside.meeting.repository.MeetingRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
public class AutoCompleteService {
    private static final Logger log = LoggerFactory.getLogger(AutoCompleteService.class);
    private final MeetingRepository meetings;
    private final InterviewSessionRepository interviews;

    public AutoCompleteService(MeetingRepository meetings, InterviewSessionRepository interviews) {
        this.meetings = meetings;
        this.interviews = interviews;
    }

    @Transactional
    public void run() {
        Instant now = Instant.now();
        int m = meetings.autoComplete(now), i = interviews.autoComplete(now);
        if (m + i > 0) log.info("Auto-completed {} meeting(s) and {} interview(s)", m, i);
    }
}
