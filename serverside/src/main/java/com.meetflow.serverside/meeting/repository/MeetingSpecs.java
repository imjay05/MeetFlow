package com.meetflow.serverside.meeting.repository;

import com.meetflow.serverside.common.enums.EventMode;
import com.meetflow.serverside.common.enums.EventStatus;
import com.meetflow.serverside.common.util.Texts;
import com.meetflow.serverside.meeting.entity.Meeting;
import com.meetflow.serverside.meeting.entity.MeetingParticipant;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import org.springframework.data.jpa.domain.Specification;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public final class MeetingSpecs {
    private MeetingSpecs() {
    }

    public static Specification<Meeting> search(Long hostId, String q, EventStatus status,
                                                EventMode mode, Instant from, Instant to) {
        return (root, query, cb) -> {
            List<Predicate> ps = new ArrayList<>();
            if (hostId != null) ps.add(cb.equal(root.get("host").get("id"), hostId));

            if (status != null) ps.add(cb.equal(root.get("status"), status));

            if (mode != null) ps.add(cb.equal(root.get("mode"), mode));

            if (from != null) ps.add(cb.greaterThanOrEqualTo(root.<Instant>get("startTime"), from));

            if (to != null) ps.add(cb.lessThan(root.<Instant>get("startTime"), to));

            if (q != null && !q.isBlank()) {
                String pattern = Texts.like(q);
                Subquery<Long> sub = query.subquery(Long.class);
                Root<MeetingParticipant> p = sub.from(MeetingParticipant.class);
                sub.select(p.<Long>get("id")).where(cb.equal(p.get("meeting"), root), cb.like(p.<String>get("email"), pattern, '\\'));
                ps.add(cb.or(cb.like(cb.lower(root.<String>get("title")), pattern, '\\'), cb.exists(sub)));
            }

            return cb.and(ps.toArray(new Predicate[0]));
        };
    }
}