package com.meetflow.serverside.jobposition.service;

import com.meetflow.serverside.candidate.repository.CandidateProcessRepository;
import com.meetflow.serverside.candidate.repository.CandidateSpecs;
import com.meetflow.serverside.common.exception.ConflictException;
import com.meetflow.serverside.common.exception.NotFoundException;
import com.meetflow.serverside.common.util.Texts;
import com.meetflow.serverside.jobposition.dto.JobPositionRequest;
import com.meetflow.serverside.jobposition.dto.JobPositionResponse;
import com.meetflow.serverside.jobposition.entity.JobPosition;
import com.meetflow.serverside.jobposition.repository.JobPositionRepository;
import com.meetflow.serverside.statistics.entity.StatMetric;
import com.meetflow.serverside.statistics.repository.RecruitmentStatisticsRepository;
import com.meetflow.serverside.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class JobPositionService {
    private final UserRepository users;
    private final JobPositionRepository jobs;
    private final RecruitmentStatisticsRepository stats;
    private final CandidateProcessRepository processes;

    @Transactional(readOnly = true)
    public List<JobPositionResponse> list(Long hostId) {
        Map<Long, Map<StatMetric, Long>> totals = totals(hostId);
        Map<Long, Long> prog = Texts.idCounts(processes.countInProgressByJob(hostId));

        return jobs.findByHostIdOrderByTitleAsc(hostId)
                   .stream()
                   .map(j -> dto(j, totals, prog))
                   .toList();
    }

    @Transactional(readOnly = true)
    public JobPositionResponse get(Long hostId, Long id) {
        return dto(find(hostId, id), totals(hostId), Texts.idCounts(processes.countInProgressByJob(hostId)));
    }

    @Transactional
    public JobPositionResponse create(Long hostId, JobPositionRequest req) {
        String title = Texts.clean(req.title());

        if (jobs.existsByHostIdAndTitleIgnoreCase(hostId, title)){
            throw new ConflictException("You already have a job position called \"" + title + "\"");
        }

        JobPosition job = new JobPosition();
        job.setHost(users.getReferenceById(hostId));
        job.setTitle(title);
        job.setDescription(Texts.blankToNull(req.description()));
        job.setActive(req.active() == null || req.active());

        return dto(jobs.save(job), Map.of(), Map.of());
    }

    @Transactional
    public JobPositionResponse update(Long hostId, Long id, JobPositionRequest req) {
        JobPosition jobPosition = find(hostId, id);
        String title = Texts.clean(req.title());

        if (jobs.existsByHostIdAndTitleIgnoreCaseAndIdNot(hostId, title, id)){
            throw new ConflictException("You already have a job position called \"" + title + "\"");
        }

        jobPosition.setTitle(title);
        jobPosition.setDescription(Texts.blankToNull(req.description()));

        if (req.active() != null){
            jobPosition.setActive(req.active());
        }

        return dto(jobPosition, totals(hostId), Texts.idCounts(processes.countInProgressByJob(hostId)));
    }


    @Transactional
    public void delete(Long hostId, Long id) {
        JobPosition jobPosition = find(hostId, id);

        if (processes.count(CandidateSpecs.search(hostId, null, id, null)) > 0 || totals(hostId).containsKey(id)) {
            throw new ConflictException("This position already has recruitment history. Deactivate it instead of deleting.");
        }

        jobs.delete(jobPosition);
    }

    private JobPosition find(Long hostId, Long id) {
        return jobs.findByIdAndHostId(id, hostId)
                   .orElseThrow(() -> new NotFoundException("Job position not found"));
    }

    private Map<Long, Map<StatMetric, Long>> totals(Long hostId) {
        Map<Long, Map<StatMetric, Long>> map = new HashMap<>();
        for (Object[] r : stats.totalsByJobAndMetric(hostId)) {
            map.computeIfAbsent((Long) r[0], k -> new EnumMap<>(StatMetric.class)).put((StatMetric) r[1], ((Number) r[2]).longValue());
        }
        return map;
    }

    private JobPositionResponse dto(JobPosition jobPosition, Map<Long, Map<StatMetric, Long>> totals, Map<Long, Long> prog) {
        Map<StatMetric, Long> t = totals.getOrDefault(jobPosition.getId(), Map.of());
        return new JobPositionResponse(jobPosition.getId(), jobPosition.getTitle(),
                                       jobPosition.getDescription(), jobPosition.isActive(), jobPosition.getCreatedAt(),
                                       t.getOrDefault(StatMetric.INTERVIEWED, 0L), t.getOrDefault(StatMetric.REJECTED, 0L),
                                       t.getOrDefault(StatMetric.SELECTED, 0L), prog.getOrDefault(jobPosition.getId(), 0L));
    }
}
