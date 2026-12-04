package org.example.model.exception;

/**
 * Thrown when the actor has the wrong role or touches a resource owned by someone else.
 */
public class AccessDeniedException extends DomainException {

    private static final long serialVersionUID = 1L;

    public AccessDeniedException(String message) {
        super(message);
    }
}
