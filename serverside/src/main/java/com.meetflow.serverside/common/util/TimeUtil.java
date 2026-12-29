package com.meetflow.serverside.common.util;

import com.meetflow.serverside.common.exception.BadRequestException;
import com.meetflow.serverside.user.entity.User;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public final class TimeUtil {
    public static final Instant MIN = Instant.parse("1970-01-01T00:00:00Z");
    public static final Instant MAX = Instant.parse("3000-01-01T00:00:00Z");
    private static final DateTimeFormatter SHORT = DateTimeFormatter.ofPattern("d MMM, HH:mm", Locale.ENGLISH);
    
    private TimeUtil() {
    }

    public static ZoneId zone(String tz, User host) {
        String z = Texts.blank(tz) ? host.getTimezone() : tz.trim();
        try { 
            return ZoneId.of(z); 
        } catch (DateTimeException e) { 
            throw new BadRequestException("Invalid timezone: " + z); 
        }
    }

    public static Instant toInstant(LocalDate d, LocalTime t, ZoneId z) { 
        return ZonedDateTime.of(d, t, z).toInstant(); 
    }

    public static Instant startOfDay(LocalDate d, ZoneId z) { 
        return d.atStartOfDay(z).toInstant(); 
    }

    public static String format(Instant i, ZoneId z) { 
        return SHORT.format(i.atZone(z)); 
    }

    public static void validateWindow(Instant start, Instant end, boolean requireFuture) {
        if (!end.isAfter(start)){
            throw new BadRequestException("End time must be after start time");
        }

        if (Duration.between(start, end).compareTo(Duration.ofHours(24)) > 0){
            throw new BadRequestException("An event cannot be longer than 24 hours");
        }

        if (requireFuture && start.isBefore(Instant.now().minusSeconds(60))){
            throw new BadRequestException("Start time must be in the future");
        }
    }

    /** Accepts "2026-12-01T00:00:00Z" and "2026-12-01T00:00:00+05:30". */
    public static Instant parseInstant(String v) {
        try { 
            return OffsetDateTime.parse(v).toInstant(); 
        } catch (DateTimeException e) { 
            throw new BadRequestException("Invalid date-time: " + v); 
        }
    }
}
