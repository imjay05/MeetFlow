package com.meetflow.serverside.common.util;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class Texts {
    private Texts() {}
    public static boolean blank(String s) {
        return s == null || s.isBlank();
    }

    public static String blankToNull(String s) {
        return blank(s) ? null : s.trim();
    }

    public static String clean(String s) {
        return s == null ? null : s.trim().replaceAll("\\s+", " ");
    }

    public static String like(String q) {
        return "%" + q.trim()
                      .toLowerCase(Locale.ROOT)
                      .replace("\\", "\\\\")
                      .replace("%", "\\%")
                      .replace("_", "\\_") + "%";
    }

    public static Map<Long, Long> idCounts(List<Object[]> rows) {
        Map<Long, Long> m = new HashMap<>();
        
        for (Object[] r : rows){
            m.put((Long) r[0], ((Number) r[1]).longValue());
        }

        return m;
    }
}
