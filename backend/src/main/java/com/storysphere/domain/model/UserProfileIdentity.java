package com.storysphere.domain.model;

public record UserProfileIdentity(
        Long id,
        String username,
        String displayName,
        String bio,
        String avatarUrl
) {
}
