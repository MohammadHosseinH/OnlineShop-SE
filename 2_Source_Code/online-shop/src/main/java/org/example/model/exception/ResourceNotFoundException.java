package org.example.model.exception;

/**
 * Thrown when a requested user, product, order, address or category does not exist.
 */
public class ResourceNotFoundException extends DomainException {

    private static final long serialVersionUID = 1L;

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
