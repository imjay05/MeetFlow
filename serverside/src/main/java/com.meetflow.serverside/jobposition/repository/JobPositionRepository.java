package com.meetflow.serverside.jobposition.repository;

import com.meetflow.serverside.jobposition.entity.JobPosition;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface JobPositionRepository extends JpaRepository<JobPosition, Long> {
    List<JobPosition> findByHostIdOrderByTitleAsc(Long hostId);

    Optional<JobPosition> findByIdAndHostId(Long id, Long hostId);

    boolean existsByHostIdAndTitleIgnoreCase(Long hostId, String title);

    boolean existsByHostIdAndTitleIgnoreCaseAndIdNot(Long hostId, String title, Long id);
}
