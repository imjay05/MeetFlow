package com.meetflow.serverside.meeting.repository;

import com.meetflow.serverside.meeting.entity.MeetingActionItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MeetingActionItemRepository extends JpaRepository<MeetingActionItem, Long> {
    List<MeetingActionItem> findByMeetingIdOrderByIdAsc(Long meetingId);
    Optional<MeetingActionItem> findByIdAndMeetingId(Long id, Long meetingId);
}
