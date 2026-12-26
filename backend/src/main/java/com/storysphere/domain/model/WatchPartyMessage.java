package com.storysphere.domain.model;

import java.time.Instant;

public record WatchPartyMessage(
        Long id,
        Long userId,
        String authorName,
        String body,
        Instant createdAt
) {
}
