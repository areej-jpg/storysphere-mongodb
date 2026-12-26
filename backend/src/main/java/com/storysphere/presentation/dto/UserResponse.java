package com.storysphere.presentation.dto;

public record UserResponse(
        Long id,
        String username,
        String email,
        String displayName
) {
}
