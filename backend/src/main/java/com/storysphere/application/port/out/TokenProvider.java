package com.storysphere.application.port.out;

import com.storysphere.domain.model.User;

/**
 * Issues and validates authentication tokens for users.
 */
public interface TokenProvider {

    String generateToken(User user);

    Long extractUserId(String token);

    boolean isValid(String token);

    long getExpirationMs();
}
