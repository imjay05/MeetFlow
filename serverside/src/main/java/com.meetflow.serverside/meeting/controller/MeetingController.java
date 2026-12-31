package com.meetflow.serverside.meeting.controller;

import com.meetflow.serverside.common.dto.PageResponse;
import com.meetflow.serverside.meeting.dto.*;
import com.meetflow.serverside.meeting.service.MeetingService;
import com.meetflow.serverside.meeting.service.MeetingWorkflowService;
import com.meetflow.serverside.security.AppUserDetails;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/meetings")
@Tag(name = "Meetings")
public class MeetingController {
    private final MeetingService meetings;
    private final MeetingWorkflowService workflow;

    public MeetingController(MeetingService meetings, MeetingWorkflowService workflow) {
        this.meetings = meetings;
        this.workflow = workflow;
    }

    @PostMapping
    public ResponseEntity<MeetingResponse> create(@AuthenticationPrincipal AppUserDetails me, @Valid @RequestBody MeetingRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                             .body(meetings.create(me.getId(), req));
    }

    @GetMapping
    public PageResponse<MeetingListItem> list(@AuthenticationPrincipal AppUserDetails me, MeetingQuery q) {
        return meetings.list(me.getId(), q);
    }

    @GetMapping("/{id}")
    public MeetingResponse get(@AuthenticationPrincipal AppUserDetails me, @PathVariable Long id) {
        return meetings.get(me.getId(), id);
    }

    @PutMapping("/{id}")
    public MeetingResponse update(@AuthenticationPrincipal AppUserDetails me,
                                  @PathVariable Long id,
                                  @Valid @RequestBody MeetingUpdateRequest req) {
        return meetings.update(me.getId(), id, req);
    }

    @PostMapping("/{id}/reschedule")
    public MeetingResponse reschedule(@AuthenticationPrincipal AppUserDetails me,
                                      @PathVariable Long id,
                                      @Valid @RequestBody RescheduleRequest req) {
        return meetings.reschedule(me.getId(), id, req);
    }

    @PostMapping("/{id}/cancel")
    public MeetingResponse cancel(@AuthenticationPrincipal AppUserDetails me, @PathVariable Long id) {
        return meetings.cancel(me.getId(), id);
    }

    @PostMapping("/{id}/complete")
    public MeetingResponse complete(@AuthenticationPrincipal AppUserDetails me, @PathVariable Long id) {
        return meetings.complete(me.getId(), id);
    }

    @PutMapping("/{id}/attendance")
    public MeetingResponse attendance(@AuthenticationPrincipal AppUserDetails me,
                                      @PathVariable Long id,
                                      @Valid @RequestBody AttendanceRequest req) {
        return workflow.recordAttendance(me.getId(), id, req);
    }

    @PutMapping("/{id}/summary")
    public MeetingResponse summary(@AuthenticationPrincipal AppUserDetails me,
                                   @PathVariable Long id,
                                   @Valid @RequestBody SummaryRequest req) {
        return workflow.saveSummary(me.getId(), id, req);
    }

    @GetMapping("/{id}/action-items")
    public List<ActionItemResponse> actionItems(@AuthenticationPrincipal AppUserDetails me, @PathVariable Long id) {
        return workflow.listActionItems(me.getId(), id);
    }

    @PostMapping("/{id}/action-items")
    public ResponseEntity<ActionItemResponse> addActionItem(@AuthenticationPrincipal AppUserDetails me,
                                                            @PathVariable Long id,
                                                            @Valid @RequestBody ActionItemRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                             .body(workflow.addActionItem(me.getId(), id, req));
    }

    @PutMapping("/{id}/action-items/{itemId}")
    public ActionItemResponse updateActionItem(@AuthenticationPrincipal AppUserDetails me,
                                               @PathVariable Long id,
                                               @PathVariable Long itemId,
                                               @Valid @RequestBody ActionItemRequest req) {
        return workflow.updateActionItem(me.getId(), id, itemId, req);
    }

    @DeleteMapping("/{id}/action-items/{itemId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteActionItem(@AuthenticationPrincipal AppUserDetails me,
                                 @PathVariable Long id,
                                 @PathVariable Long itemId) {
        workflow.deleteActionItem(me.getId(), id, itemId);
    }

    @GetMapping("/{id}/activity")
    public List<ActivityResponse> activity(@AuthenticationPrincipal AppUserDetails me,
                                           @PathVariable Long id) {
        return workflow.history(me.getId(), id);
    }
}
