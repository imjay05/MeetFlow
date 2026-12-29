package com.meetflow.serverside.common.util;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.Set;

public final class PageUtil {
    private PageUtil() {}

    /** Whitelisted sort fields only; id is a tie-breaker so paging is stable. */
    public static Pageable of(Integer page, Integer size, String sortBy, String direction, Set<String> allowed, String defaultSort) {
        int p = page == null ? 0 : Math.max(page, 0);
        int s = (size == null || size <= 0) ? 10 : Math.min(size, 100);
        String prop = sortBy != null && allowed.contains(sortBy) ? sortBy : defaultSort;
        Sort.Direction dir = "asc".equalsIgnoreCase(direction) ? Sort.Direction.ASC : Sort.Direction.DESC;

        return PageRequest.of(p, s, Sort.by(dir, prop)
                          .and(Sort.by(Sort.Direction.DESC, "id")));
    }
}
