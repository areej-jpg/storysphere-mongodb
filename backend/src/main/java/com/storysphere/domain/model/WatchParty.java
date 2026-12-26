package com.storysphere.domain.model;

import java.time.Instant;
import java.util.List;

public record WatchParty(
        Long id,
        String movieTitle,
        String description,
        Instant startsAt,
        Long hostUserId,
        String hostName,
        List<WatchPartyAttendee> attendees,
        List<WatchPartyMessage> messages,
        Instant createdAt
) {
}
