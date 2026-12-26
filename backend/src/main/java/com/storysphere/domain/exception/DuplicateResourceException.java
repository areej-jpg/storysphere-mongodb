package com.storysphere.domain.exception;

/**
 * Thrown when creating a resource that conflicts with an existing one.
 * Maps to HTTP 409 in the presentation layer.
 */
public class DuplicateResourceException extends DomainException {

    public DuplicateResourceException(String message) {
        super(message);
    }
}
