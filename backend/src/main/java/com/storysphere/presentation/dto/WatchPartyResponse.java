package com.storysphere.presentation.dto;

import java.time.Instant;
import java.util.List;

public record WatchPartyResponse(
        Long id,
        String movieTitle,
        String description,
        Instant startsAt,
        Long hostUserId,
        String hostName,
        boolean isHost,
        boolean isAttending,
        List<WatchPartyAttendeeResponse> attendees,
        List<WatchPartyMessageResponse> messages,
        Instant createdAt
) {
}
