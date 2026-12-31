package com.meetflow.serverside.meeting.repository;

import com.meetflow.serverside.meeting.entity.Meeting;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface MeetingRepository extends JpaRepository<Meeting, Long>, JpaSpecificationExecutor<Meeting> {
    Optional<Meeting> findByIdAndHostId(Long id, Long hostId);
    long countByCreatedAtAfter(Instant after);

    @Query("""
            select m from Meeting m where m.host.id = :hostId and 
            m.status <> com.meetflow.serverside.common.enums.EventStatus.CANCELLED
            and m.startTime < :end and m.endTime > :start and m.id <> :excludeId order by m.startTime""")
    List<Meeting> findOverlapping(@Param("hostId") Long hostId,
                                  @Param("start") Instant start,
                                  @Param("end") Instant end,
                                  @Param("excludeId") Long excludeId);

    @Override
    @EntityGraph(attributePaths = "host")
    Page<Meeting> findAll(Specification<Meeting> spec, Pageable pageable);

    @Query("select m from Meeting m where m.host.id = :hostId " +
            "and m.startTime < :to and m.endTime > :from order by m.startTime")
    List<Meeting> findInRange(@Param("hostId") Long hostId,
                              @Param("from") Instant from,
                              @Param("to") Instant to);

    @Query("""
            select m.status, m.mode, count(m) from Meeting m
            where m.host.id = :hostId and m.startTime >= :from 
            and m.startTime < :to group by m.status, m.mode""")
    List<Object[]> countByStatusAndMode(@Param("hostId") Long hostId,
                                        @Param("from") Instant from,
                                        @Param("to") Instant to);

    @Query("""
            select count(m) from Meeting m where m.host.id = :hostId and 
            m.status = com.meetflow.serverside.common.enums.EventStatus.SCHEDULED
            and m.startTime > :now and m.startTime >= :from and m.startTime < :to""")
    long countUpcoming(@Param("hostId") Long hostId,
                       @Param("now") Instant now,
                       @Param("from") Instant from,
                       @Param("to") Instant to);

    @Query("select m.host.id, count(m) from Meeting m where m.host.id in :ids group by m.host.id")
    List<Object[]> countByHostIds(@Param("ids") Collection<Long> ids);

    @Modifying
    @Query("update Meeting m set m.status = com.meetflow.serverside.common.enums.EventStatus.COMPLETED " +
            "where m.status = com.meetflow.serverside.common.enums.EventStatus.SCHEDULED " +
            "and m.endTime < :now")
    int autoComplete(@Param("now") Instant now);
}
