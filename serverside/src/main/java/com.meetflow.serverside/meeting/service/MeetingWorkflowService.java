package com.meetflow.serverside.meeting.service;

import com.meetflow.serverside.common.enums.EventStatus;
import com.meetflow.serverside.common.exception.BadRequestException;
import com.meetflow.serverside.common.exception.ConflictException;
import com.meetflow.serverside.common.exception.NotFoundException;
import com.meetflow.serverside.common.util.Texts;
import com.meetflow.serverside.meeting.dto.AttendanceRequest;
import com.meetflow.serverside.meeting.entity.Meeting;
import com.meetflow.serverside.meeting.entity.MeetingAttendance;
import com.meetflow.serverside.meeting.repository.*;
import com.meetflow.serverside.meeting.dto.*;
import com.meetflow.serverside.meeting.entity.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MeetingWorkflowService {
    private final MeetingRepository meetings;
    private final MeetingParticipantRepository participants;
    private final MeetingAttendanceRepository attendances;
    private final MeetingActionItemRepository actionItems;
    private final MeetingActivityRepository activities;
    private final ActivityLogger activity;
    private final MeetingService meetingService;

    @Transactional
    public MeetingResponse recordAttendance(Long hostId, Long meetingId, AttendanceRequest req) {
        Meeting meet = find(hostId, meetingId);

        if (meet.getStatus() != EventStatus.COMPLETED) {
            throw new ConflictException("Attendance can only be recorded after the meeting is completed");
        }

        Map<Long, MeetingParticipant> byId = participants.findByMeetingIdOrderByIdAsc(meet.getId())
                                                         .stream()
                                                         .collect(Collectors.toMap(MeetingParticipant::getId, p -> p));

        Map<Long, MeetingAttendance> existing = attendances.findByMeetingId(meet.getId())
                                                           .stream()
                                                           .collect(Collectors.toMap(a -> a.getParticipant().getId(), a -> a));

        Set<Long> seen = new HashSet<>();
        for (AttendanceItem item : req.records()) {
            MeetingParticipant participant = byId.get(item.participantId());

            if (participant == null){
                throw new BadRequestException("Participant " + item.participantId() + " does not belong to this meeting");
            }

            if (!seen.add(item.participantId())){
                throw new BadRequestException("Participant " + item.participantId() + " appears twice");
            }

            MeetingAttendance attendance = existing.get(participant.getId());
            if (attendance == null) {
                attendance = new MeetingAttendance();
                attendance.setMeeting(meet);
                attendance.setParticipant(participant);
            }

            attendance.setStatus(item.status());
            attendances.save(attendance);
        }

        activity.log(meet, ActivityType.ATTENDANCE_RECORDED, req.records().size() + " attendance record(s) saved");
        return meetingService.toResponse(meet);
    }

    @Transactional
    public MeetingResponse saveSummary(Long hostId, Long meetingId, SummaryRequest req) {
        Meeting meet = find(hostId, meetingId);

        if (meet.getStatus() != EventStatus.COMPLETED){
            throw new ConflictException("A summary can only be added after the meeting is completed");
        }

        meet.setSummary(Texts.blankToNull(req.summary()));
        meet.setDiscussionPoints(Texts.blankToNull(req.discussionPoints()));
        meet.setDecisions(Texts.blankToNull(req.decisions()));

        activity.log(meet, ActivityType.SUMMARY_SAVED, "Summary saved");

        return meetingService.toResponse(meet);
    }

    @Transactional(readOnly = true)
    public List<ActionItemResponse> listActionItems(Long hostId, Long meetingId) {
        return actionItems.findByMeetingIdOrderByIdAsc(find(hostId, meetingId)
                          .getId())
                          .stream()
                          .map(this::dto)
                          .toList();
    }

    @Transactional
    public ActionItemResponse addActionItem(Long hostId, Long meetingId, ActionItemRequest req) {
        MeetingActionItem item = new MeetingActionItem();
        item.setMeeting(findNotCancelled(hostId, meetingId));
        apply(item, req);
        return dto(actionItems.save(item));
    }

    @Transactional
    public ActionItemResponse updateActionItem(Long hostId, Long meetingId, Long itemId, ActionItemRequest req) {
        Meeting meet = findNotCancelled(hostId, meetingId);
        MeetingActionItem item = actionItems.findByIdAndMeetingId(itemId, meet.getId())
                                         .orElseThrow(() -> new NotFoundException("Action item not found"));
        apply(item, req);
        return dto(item);
    }

    @Transactional
    public void deleteActionItem(Long hostId, Long meetingId, Long itemId) {
        Meeting meet = findNotCancelled(hostId, meetingId);
        actionItems.delete(actionItems.findByIdAndMeetingId(itemId, meet.getId()).orElseThrow(() -> new NotFoundException("Action item not found")));
    }

    @Transactional(readOnly = true)
    public List<ActivityResponse> history(Long hostId, Long meetingId) {
        return activities.findByMeetingIdOrderByCreatedAtDescIdDesc(find(hostId, meetingId).getId())
                         .stream()
                         .map(a -> new ActivityResponse(a.getId(), a.getType(),
                                                                      a.getDetails(), a.getCreatedAt()))
                         .toList();
    }

    private void apply(MeetingActionItem item, ActionItemRequest req) {
        item.setDescription(Texts.clean(req.description()));
        item.setAssignee(Texts.blankToNull(req.assignee()));
        item.setDueDate(req.dueDate());

        if (req.completed() != null){
            item.setCompleted(req.completed());
        }
    }

    private ActionItemResponse dto(MeetingActionItem item) {
        return new ActionItemResponse(item.getId(), item.getDescription(),
                                      item.getAssignee(), item.getDueDate(),
                                      item.isCompleted());
    }

    private Meeting find(Long hostId, Long id) {
        return meetings.findByIdAndHostId(id, hostId)
                       .orElseThrow(() -> new NotFoundException("Meeting not found"));
    }

    private Meeting findNotCancelled(Long hostId, Long id) {
        Meeting m = find(hostId, id);
        if (m.getStatus() == EventStatus.CANCELLED){
            throw new ConflictException("This meeting is cancelled");
        }
        return m;
    }
}
