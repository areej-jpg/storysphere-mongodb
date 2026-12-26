package com.storysphere.domain.exception;

/**
 * Thrown when a domain invariant or business rule is violated.
 * Maps to HTTP 422 in the presentation layer.
 */
public class BusinessRuleViolationException extends DomainException {

    public BusinessRuleViolationException(String message) {
        super(message);
    }
}
