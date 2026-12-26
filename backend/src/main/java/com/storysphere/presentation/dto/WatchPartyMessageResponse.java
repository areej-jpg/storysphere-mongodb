package com.storysphere.presentation.dto;

import java.time.Instant;

public record WatchPartyMessageResponse(
        Long id,
        Long userId,
        String authorName,
        String body,
        Instant createdAt
) {
}
