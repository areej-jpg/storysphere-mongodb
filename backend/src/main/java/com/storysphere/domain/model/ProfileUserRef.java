package com.storysphere.domain.model;

public record ProfileUserRef(
        Long id,
        String username,
        String displayName,
        String avatarUrl
) {
}
