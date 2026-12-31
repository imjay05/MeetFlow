package com.meetflow.serverside.meeting.service;

import com.meetflow.serverside.common.dto.PageResponse;
import com.meetflow.serverside.common.enums.EventStatus;
import com.meetflow.serverside.common.exception.ConflictException;
import com.meetflow.serverside.common.exception.NotFoundException;
import com.meetflow.serverside.common.exception.UnauthorizedException;
import com.meetflow.serverside.common.util.*;
import com.meetflow.serverside.meeting.dto.*;
import com.meetflow.serverside.meeting.entity.*;
import com.meetflow.serverside.meeting.repository.*;
import com.meetflow.serverside.notification.entity.NotificationType;
import com.meetflow.serverside.notification.service.NotificationService;
import com.meetflow.serverside.user.entity.User;
import com.meetflow.serverside.user.repository.UserRepository;
import com.meetflow.serverside.user.service.HostLock;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MeetingService {
    private static final Set<String> SORTABLE = Set.of("startTime", "title", "status", "createdAt");

    private final HostLock hostLock;
    private final UserRepository users;
    private final MeetingRepository meetings;
    private final MeetingParticipantRepository participants;
    private final MeetingAttendanceRepository attendances;
    private final MeetingActionItemRepository actionItems;
    private final ActivityLogger activity;
    private final NotificationService notifications;

    @Transactional
    public MeetingResponse create(Long hostId, MeetingRequest req) {
        User host = hostLock.acquire(hostId);
        ZoneId zone = TimeUtil.zone(req.timezone(), host);
        Instant start = TimeUtil.toInstant(req.date(), req.startTime(), zone);
        Instant end = TimeUtil.toInstant(req.date(), req.endTime(), zone);
        TimeUtil.validateWindow(start, end, true);

        EventRules.ModeFields mode = EventRules.validate(req.mode(), req.meetingLink(), req.location());
        List<String> emails = EmailUtil.normalizeAll(req.participantEmails());
        assertNoOverlap(hostId, start, end, -1L, zone);

        Meeting meet = new Meeting();
        meet.setHost(host); meet.setTitle(Texts.clean(req.title()));
        meet.setDescription(Texts.blankToNull(req.description()));
        meet.setAgenda(Texts.blankToNull(req.agenda()));
        meet.setStartTime(start);
        meet.setEndTime(end);
        meet.setMode(req.mode());
        meet.setMeetingLink(mode.link());
        meet.setLocation(mode.location());
        meet.setStatus(EventStatus.SCHEDULED);

        meet = meetings.save(meet);

        for (String e : emails) {
            addParticipant(meet, e);
        }

        activity.log(meet, ActivityType.CREATED, "Meeting created for " + TimeUtil.format(start, zone));

        notifications.queueMeetingEmails(NotificationType.MEETING_CREATED, meet, emails, zone);
        notifications.scheduleMeetingReminders(meet, emails, zone);

        return toResponse(meet);

    }

    @Transactional
    public MeetingResponse update(Long hostId, Long id, MeetingUpdateRequest req) {
        User host = hostLock.acquire(hostId);
        Meeting meet = find(hostId, id);
        requireScheduled(meet);
        ZoneId zone = ZoneId.of(host.getTimezone());

        EventRules.ModeFields mode = EventRules.validate(req.mode(), req.meetingLink(), req.location());
        meet.setTitle(Texts.clean(req.title()));
        meet.setDescription(Texts.blankToNull(req.description()));
        meet.setAgenda(Texts.blankToNull(req.agenda()));
        meet.setMode(req.mode());
        meet.setMeetingLink(mode.link());
        meet.setLocation(mode.location());

        if (req.participantEmails() != null) {
            syncParticipants(meet, EmailUtil.normalizeAll(req.participantEmails()), zone);
        }

        activity.log(meet, ActivityType.UPDATED, "Meeting details updated");

        return toResponse(meet);
    }

    private void syncParticipants(Meeting meet, List<String> wanted, ZoneId zone) {
        List<MeetingParticipant> current = participants.findByMeetingIdOrderByIdAsc(m.getId());
        Set<String> existing = current.stream()
                                      .map(MeetingParticipant::getEmail)
                                      .collect(Collectors.toSet());

        List<String> added = new ArrayList<>();
        for (String e : wanted) {
            if (!existing.contains(e)) {
                addParticipant(meet, e);
                added.add(e);
                activity.log(meet, ActivityType.PARTICIPANT_ADDED, e);
            }
        }

        for (MeetingParticipant p : current){
            if (!wanted.contains(p.getEmail())) {
                notifications.cancelForMeetingRecipient(meet.getId(), p.getEmail());
                participants.delete(p);
                activity.log(meet, ActivityType.PARTICIPANT_REMOVED, p.getEmail());
            }
        }

        if (!added.isEmpty()) {
            notifications.queueMeetingEmails(NotificationType.MEETING_CREATED, meet, added, zone);
            notifications.scheduleMeetingReminders(meet, added, zone);
        }
    }

    private void addParticipant(Meeting meet, String email) {
        MeetingParticipant participant = new MeetingParticipant();
        participant.setMeeting(meet);
        participant.setEmail(email);
        participants.save(participant);
    }

    @Transactional
    public MeetingResponse reschedule(Long hostId, Long id, RescheduleRequest req) {
        User host = hostLock.acquire(hostId);
        Meeting meet = find(hostId, id);
        requireScheduled(meet);

        ZoneId zone = TimeUtil.zone(req.timezone(), host);
        Instant start = TimeUtil.toInstant(req.date(), req.startTime(), zone);
        Instant end = TimeUtil.toInstant(req.date(), req.endTime(), zone);
        TimeUtil.validateWindow(start, end, true);
        assertNoOverlap(hostId, start, end, meet.getId(), zone);

        String before = TimeUtil.format(meet.getStartTime(), zone);
        meet.setStartTime(start);
        meet.setEndTime(end);
        meet.setScheduleVersion(meet.getScheduleVersion() + 1);

        notifications.cancelPendingForMeeting(meet.getId());
        List<String> emails = participantEmails(meet);
        notifications.queueMeetingEmails(NotificationType.MEETING_RESCHEDULED, meet, emails, zone);
        notifications.scheduleMeetingReminders(meet, emails, zone);
        activity.log(meet, ActivityType.RESCHEDULED, "Moved from " + before + " to " + TimeUtil.format(start, zone));
        return toResponse(meet);
    }

    @Transactional
    public MeetingResponse cancel(Long hostId, Long id) {
        User host = hostLock.acquire(hostId);
        Meeting meet = find(hostId, id);
        requireScheduled(meet);
        meet.setStatus(EventStatus.CANCELLED);
        notifications.cancelPendingForMeeting(meet.getId());
        notifications.queueMeetingEmails(NotificationType.MEETING_CANCELLED, meet, participantEmails(meet), ZoneId.of(host.getTimezone()));
        activity.log(meet, ActivityType.CANCELLED, "Meeting cancelled");
        return toResponse(meet);
    }

    //Host marks a meeting done (the scheduler also does it automatically after the end time).
    @Transactional
    public MeetingResponse complete(Long hostId, Long id) {
        hostLock.acquire(hostId);
        Meeting meet = find(hostId, id);
        requireScheduled(meet);
        meet.setStatus(EventStatus.COMPLETED);
        notifications.cancelRemindersForMeeting(meet.getId());
        activity.log(meet, ActivityType.COMPLETED, "Marked as completed");
        return toResponse(meet);
    }

    @Transactional(readOnly = true)
    public MeetingResponse get(Long hostId, Long id) {
        return toResponse(find(hostId, id));
    }

    @Transactional(readOnly = true)
    public PageResponse<MeetingListItem> list(Long hostId, MeetingQuery q) {
        User host = users.findById(hostId)
                         .orElseThrow(() -> new UnauthorizedException("Account not found"));

        return search(hostId, q, ZoneId.of(host.getTimezone()));
    }

    // hostId == null means all hosts (admin).
    @Transactional(readOnly = true)
    public PageResponse<MeetingListItem> search(Long hostId, MeetingQuery query, ZoneId zone) {
        Instant from = query.from() == null ? null : TimeUtil.startOfDay(query.from(), zone);

        Instant to = query.to() == null ? null : TimeUtil.startOfDay(query.to().plusDays(1), zone);

        Page<Meeting> page = meetings.findAll(MeetingSpecs.search(hostId, query.q(), query.status(), query.mode(), from, to),
                PageUtil.of(query.page(), query.size(), query.sortBy(), query.direction(), SORTABLE, "startTime"));

        Map<Long, Long> counts = page.isEmpty() ? Map.of()
                : Texts.idCounts(participants.countByMeetingIds(page.getContent().stream().map(Meeting::getId).toList()));

        return PageResponse.of(page, meet -> new MeetingListItem(meet.getId(), meet.getTitle(),
                                                                         meet.getStartTime(), meet.getEndTime(),
                                                                         meet.getMode(), meet.getStatus(),
                                                                         counts.getOrDefault(meet.getId(), 0L),
                                                                         meet.getHost().getEmail()));
    }

    /** Call inside a transaction. */
    public MeetingResponse toResponse(Meeting meet) {
        Map<Long, AttendanceStatus> att = attendances.findByMeetingId(meet.getId()).stream()
                                                     .collect(Collectors.toMap(
                                                             a -> a.getParticipant().getId(), MeetingAttendance::getStatus)
                                                     );

        List<ParticipantResponse> ps = participants.findByMeetingIdOrderByIdAsc(meet.getId())
                                                   .stream()
                                                   .map(p -> new ParticipantResponse(p.getId(), p.getEmail(),
                                                                                                      att.get(p.getId())))
                                                   .toList();

        List<ActionItemResponse> items = actionItems.findByMeetingIdOrderByIdAsc(meet.getId())
                                                    .stream()
                                                    .map(i -> new ActionItemResponse(i.getId(), i.getDescription(),
                                                                                                      i.getAssignee(), i.getDueDate(),
                                                                                                      i.isCompleted()))
                                                    .toList();

        return new MeetingResponse(meet.getId(), meet.getTitle(), meet.getDescription(),
                                   meet.getAgenda(), meet.getStartTime(), meet.getEndTime(),
                                  Duration.between(meet.getStartTime(), meet.getEndTime()).toMinutes(),
                                  meet.getMode(), meet.getMeetingLink(), meet.getLocation(),
                                  meet.getStatus(), meet.getSummary(), meet.getDiscussionPoints(),
                                  meet.getDecisions(), ps, items,
                                  meet.getCreatedAt(), meet.getUpdatedAt());
    }

    // Ownership check: someone else's meeting looks exactly like a meeting that does not exist.
    private Meeting find(Long hostId, Long id) {
        return meetings.findByIdAndHostId(id, hostId)
                       .orElseThrow(() -> new NotFoundException("Meeting not found"));
    }

    private static void requireScheduled(Meeting m) {
        if (m.getStatus() != EventStatus.SCHEDULED)
            throw new ConflictException("Only a scheduled meeting can be changed (this one is " + m.getStatus() + ")");
    }

    private List<String> participantEmails(Meeting m) {
        return participants.findByMeetingIdOrderByIdAsc(m.getId())
                           .stream()
                           .map(MeetingParticipant::getEmail)
                           .toList();
    }

    private void assertNoOverlap(Long hostId, Instant start, Instant end, Long excludeId, ZoneId zone) {
        List<Meeting> clash = meetings.findOverlapping(hostId, start, end, excludeId);
        if (!clash.isEmpty()) {
            Meeting c = clash.get(0);
            throw new ConflictException("Scheduling conflict: this overlaps with \"%s\" (%s to %s)".formatted(
                                        c.getTitle(), TimeUtil.format(c.getStartTime(), zone), TimeUtil.format(c.getEndTime(), zone)));
        }
    }
}
