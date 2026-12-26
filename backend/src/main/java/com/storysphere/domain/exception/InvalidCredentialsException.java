package com.storysphere.domain.exception;

/**
 * Thrown when login credentials are invalid or the account cannot authenticate.
 * Maps to HTTP 401 in the presentation layer.
 */
public class InvalidCredentialsException extends DomainException {

    public InvalidCredentialsException(String message) {
        super(message);
    }

    public static InvalidCredentialsException invalidLogin() {
        return new InvalidCredentialsException("Invalid email or password");
    }
}
