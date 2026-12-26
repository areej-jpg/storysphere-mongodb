package com.storysphere.presentation.dto;

public record ProfileUserResponse(
        Long id,
        String username,
        String displayName,
        String avatarUrl
) {
}
