package com.meetflow.serverside.meeting.repository;

import com.meetflow.serverside.meeting.entity.MeetingParticipant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface MeetingParticipantRepository extends JpaRepository<MeetingParticipant, Long> {
    List<MeetingParticipant> findByMeetingIdOrderByIdAsc(Long meetingId);
    List<MeetingParticipant> findByMeetingIdIn(Collection<Long> meetingIds);

    @Query("select p.meeting.id, count(p) from MeetingParticipant p " +
            "where p.meeting.id in :ids group by p.meeting.id")
    List<Object[]> countByMeetingIds(@Param("ids") Collection<Long> ids);
}
