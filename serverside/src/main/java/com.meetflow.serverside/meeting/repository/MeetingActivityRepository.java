package com.meetflow.serverside.meeting.repository;

import com.meetflow.serverside.meeting.entity.MeetingActivity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MeetingActivityRepository extends JpaRepository<MeetingActivity, Long> {
    List<MeetingActivity> findByMeetingIdOrderByCreatedAtDescIdDesc(Long meetingId);
    List<MeetingActivity> findTop15ByOrderByCreatedAtDescIdDesc();
}
