package org.example.model.exception;

/**
 * Thrown when an operation violates a business rule (stock, empty cart, double payment...).
 */
public class BusinessRuleException extends DomainException {

    private static final long serialVersionUID = 1L;

    public BusinessRuleException(String message) {
        super(message);
    }
}
