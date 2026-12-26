package com.storysphere.application.dto;

/**
 * Command to authenticate an existing user.
 */
public record LoginCommand(
        String email,
        String password
) {
}
