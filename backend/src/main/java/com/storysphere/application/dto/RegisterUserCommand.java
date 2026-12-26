package com.storysphere.application.dto;

/**
 * Command to register a new user account.
 */
public record RegisterUserCommand(
        String username,
        String email,
        String password,
        String displayName
) {
}
