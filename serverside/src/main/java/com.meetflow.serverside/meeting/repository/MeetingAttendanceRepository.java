package com.meetflow.serverside.meeting.repository;

import com.meetflow.serverside.meeting.entity.MeetingAttendance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;

public interface MeetingAttendanceRepository extends JpaRepository<MeetingAttendance, Long> {
    List<MeetingAttendance> findByMeetingId(Long meetingId);

    @Query("""
            select a.status, count(a) from MeetingAttendance a
            where a.meeting.host.id = :hostId 
            and a.meeting.startTime >= :from 
            and a.meeting.startTime < :to group by a.status""")
    List<Object[]> countByStatus(@Param("hostId") Long hostId,
                                 @Param("from") Instant from,
                                 @Param("to") Instant to);
}
