package com.meetflow.serverside.common.util;

import com.meetflow.serverside.common.exception.BadRequestException;

import java.util.*;
import java.util.regex.Pattern;

public final class EmailUtil {
    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
    
    private EmailUtil() {    
    }

    public static String normalize(String email) {
        if (email == null || email.isBlank()){
            throw new BadRequestException("Email is required");
        }

        String e = email.trim().toLowerCase(Locale.ROOT);

        if (e.length() > 255 || !EMAIL.matcher(e).matches()){
            throw new BadRequestException("Invalid email: " + email);
        }

        return e;
    }

    /** Lower-cases, validates, removes duplicates, keeps order. */
    public static List<String> normalizeAll(Collection<String> emails) {
        if (emails == null){
            return List.of();
        }

        Set<String> out = new LinkedHashSet<>();

        for (String e : emails){
            out.add(normalize(e));
        }

        return new ArrayList<>(out);
    }
}
