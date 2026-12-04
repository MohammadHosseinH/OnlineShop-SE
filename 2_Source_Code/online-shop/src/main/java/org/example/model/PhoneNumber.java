package org.example.model;

import java.util.regex.Pattern;

import org.example.model.exception.ValidationException;

/**
 * Immutable, validated phone number (spaces and dashes are removed).
 */
public final class PhoneNumber {

    private static final Pattern FORMAT = Pattern.compile("^\\+?[0-9]{10,15}$");

    private final String value;

    public PhoneNumber(String value) {
        String normalized = Validations.requireNotBlank(value, "phone number").replaceAll("[\\s-]", "");
        if (!FORMAT.matcher(normalized).matches()) {
            throw new ValidationException("phone number format is invalid");
        }
        this.value = normalized;
    }

    public String getValue() {
        return value;
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof PhoneNumber phone && value.equals(phone.value);
    }

    @Override
    public int hashCode() {
        return value.hashCode();
    }

    @Override
    public String toString() {
        return value;
    }
}
