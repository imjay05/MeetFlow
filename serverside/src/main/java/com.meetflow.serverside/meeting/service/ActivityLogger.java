package com.meetflow.serverside.meeting.service;

import com.meetflow.serverside.meeting.entity.ActivityType;
import com.meetflow.serverside.meeting.entity.Meeting;
import com.meetflow.serverside.meeting.entity.MeetingActivity;
import com.meetflow.serverside.meeting.repository.MeetingActivityRepository;
import org.springframework.stereotype.Component;

@Component
public class ActivityLogger {
    private final MeetingActivityRepository repo;
    public ActivityLogger(MeetingActivityRepository repo) {
        this.repo = repo;
    }

    public void log(Meeting m, ActivityType type, String details) {
        MeetingActivity activity = new MeetingActivity();
        activity.setMeeting(m);
        activity.setType(type);
        activity.setDetails(details != null && details.length() > 500 ? details.substring(0, 500) : details);
        repo.save(activity);
    }
}
