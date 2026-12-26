package com.storysphere.application.port.out;

/**
 * Hashes and verifies passwords. Implemented with BCrypt in infrastructure.
 */
public interface PasswordHasher {

    String hash(String rawPassword);

    boolean matches(String rawPassword, String passwordHash);
}
