package org.example.model.exception;

/**
 * Thrown when input is malformed, empty or out of its allowed range.
 */
public class ValidationException extends DomainException {

    private static final long serialVersionUID = 1L;

    public ValidationException(String message) {
        super(message);
    }
}
