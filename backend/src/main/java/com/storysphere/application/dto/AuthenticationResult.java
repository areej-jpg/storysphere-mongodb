package com.storysphere.application.dto;

/**
 * Result of a successful registration or login.
 */
public record AuthenticationResult(
        String accessToken,
        String tokenType,
        long expiresInMs,
        UserDto user
) {
}
