package org.example.model.exception;

/**
 * Base type of every error caused by a violated domain rule.
 */
public abstract class DomainException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    protected DomainException(String message) {
        super(message);
    }
}
