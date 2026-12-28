package com.meetflow.serverside.user.repository;

import com.meetflow.serverside.common.util.Texts;
import com.meetflow.serverside.user.entity.Role;
import com.meetflow.serverside.user.entity.User;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public final class UserSpecs {
    private UserSpecs() {}

    public static Specification<User> hosts(String q, Boolean active) {
        return (root, query, cb) -> {
            List<Predicate> ps = new ArrayList<>();
            ps.add(cb.equal(root.get("role"), Role.HOST));
            
            if (active != null) {
                ps.add(cb.equal(root.get("active"), active));
            }
            
            if (q != null && !q.isBlank()) {
                String p = Texts.like(q);
                ps.add(cb.or(cb.like(cb.lower(root.<String>get("fullName")), p, '\\'), 
                                              cb.like(root.<String>get("email"), p, '\\')));
            }
            
            return cb.and(ps.toArray(new Predicate[0]));
        };
    }
}
