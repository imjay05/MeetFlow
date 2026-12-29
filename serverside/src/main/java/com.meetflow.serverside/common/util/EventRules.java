package com.meetflow.serverside.common.util;

import com.meetflow.serverside.common.enums.EventMode;
import com.meetflow.serverside.common.exception.BadRequestException;

public  final class EventRules {
    private EventRules() {
    }

    public record ModeFields(String link, String location) {
    }

    /** ONLINE needs a manually pasted http(s) link, OFFLINE needs a location. The other field is cleared. */
    public static ModeFields validate(EventMode mode, String link, String location) {
        if (mode == EventMode.ONLINE) {
            if (Texts.blank(link)){
                throw new BadRequestException("A meeting link is required for online events");
            }

            if (!link.trim().matches("(?i)^https?://\\S+$")){ 
            throw new BadRequestException("The meeting link must start with http:// or https://");
            }

            return new ModeFields(link.trim(), null);
        }

        if (Texts.blank(location)){
            throw new BadRequestException("A location is required for offline events");
        }
        
        return new ModeFields(null, location.trim());
    }
}
