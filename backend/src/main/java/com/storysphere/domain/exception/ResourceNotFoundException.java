package com.storysphere.domain.exception;

/**
 * Thrown when a requested domain resource does not exist.
 * Maps to HTTP 404 in the presentation layer.
 */
public class ResourceNotFoundException extends DomainException {

    public ResourceNotFoundException(String message) {
        super(message);
    }

    public ResourceNotFoundException(String resource, Object id) {
        super("%s not found: %s".formatted(resource, id));
    }
}
