package com.meetflow.serverside.jobposition.controller;

import com.meetflow.serverside.jobposition.dto.JobPositionRequest;
import com.meetflow.serverside.jobposition.dto.JobPositionResponse;
import com.meetflow.serverside.jobposition.service.JobPositionService;
import com.meetflow.serverside.security.AppUserDetails;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/job-positions")
@Tag(name = "Job positions")
public class JobPositionController {
    private final JobPositionService service;

    public JobPositionController(JobPositionService service) {
        this.service = service;
    }

    @GetMapping
    public List<JobPositionResponse> list(@AuthenticationPrincipal AppUserDetails me) {
        return service.list(me.getId());
    }

    @GetMapping("/{id}")
    public JobPositionResponse get(@AuthenticationPrincipal AppUserDetails me,
                                   @PathVariable Long id) {
        return service.get(me.getId(), id);
    }

    @PostMapping
    public ResponseEntity<JobPositionResponse> create(@AuthenticationPrincipal AppUserDetails me,
                                                      @Valid @RequestBody JobPositionRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                             .body(service.create(me.getId(), req));
    }

    @PutMapping("/{id}")
    public JobPositionResponse update(@AuthenticationPrincipal AppUserDetails me,
                                      @PathVariable Long id,
                                      @Valid @RequestBody JobPositionRequest req) {
        return service.update(me.getId(), id, req);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@AuthenticationPrincipal AppUserDetails me,
                       @PathVariable Long id) {
        service.delete(me.getId(), id);
    }
}
