package org.example.model.exception;

/**
 * Thrown when the user is not logged in, credentials are wrong or a reset link is invalid.
 */
public class AuthenticationException extends DomainException {

    private static final long serialVersionUID = 1L;

    public AuthenticationException(String message) {
        super(message);
    }
}
