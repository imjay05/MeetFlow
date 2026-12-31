package com.meetflow.serverside.statistics.repository;

import com.meetflow.serverside.statistics.entity.RecruitmentStatistics;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

public interface RecruitmentStatisticsRepository extends JpaRepository<RecruitmentStatistics, Long> {

    /** Atomic "create the counter or add 1", so concurrent updates never lose a count. */
    @Modifying
    @Query(value = """
            INSERT INTO recruitment_statistics (host_id, job_position_id, stat_date, metric, round_name, counter)
            VALUES (:hostId, :jobId, :statDate, :metric, :roundName, 1)
            ON CONFLICT (host_id, job_position_id, stat_date, metric, round_name)
            DO UPDATE SET counter = recruitment_statistics.counter + 1""", nativeQuery = true)
    int upsert(@Param("hostId") Long hostId,
               @Param("jobId") Long jobId,
               @Param("statDate") LocalDate statDate,
               @Param("metric") String metric,
               @Param("roundName") String roundName);

    @Query("select s.jobPosition.id, s.metric, sum(s.counter) " +
            "from RecruitmentStatistics s " +
            "where s.host.id = :hostId " +
            "group by s.jobPosition.id, s.metric")
    List<Object[]> totalsByJobAndMetric(@Param("hostId") Long hostId);

    @Query("""
            select s from RecruitmentStatistics s join fetch s.jobPosition
            where s.host.id = :hostId and s.jobPosition.id in :jobIds and s.statDate between :from and :to""")
    List<RecruitmentStatistics> findRows(@Param("hostId") Long hostId,
                                         @Param("jobIds") Collection<Long> jobIds,
                                         @Param("from") LocalDate from,
                                         @Param("to") LocalDate to);

    // Admin totals leave out the demo job.
    @Query("select s.metric, sum(s.counter) " +
            "from RecruitmentStatistics s " +
            "where s.jobPosition.title <> 'Demo Software Engineer' group by s.metric")
    List<Object[]> platformTotals();

    @Query("""
            select s.roundName, sum(s.counter) from RecruitmentStatistics s
            where s.metric = com.meetflow.serverside.statistics.entity.StatMetric.ROUND_REJECTION
            and s.jobPosition.title <> 'Demo Software Engineer'
            group by s.roundName""")
    List<Object[]> platformRoundRejections();
}