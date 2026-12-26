package com.storysphere.application.dto;

/**
 * Authenticated user projection returned to the presentation layer.
 */
public record UserDto(
        Long id,
        String username,
        String email,
        String displayName
) {
}
