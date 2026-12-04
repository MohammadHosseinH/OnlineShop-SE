package org.example.model;

import java.util.Locale;
import java.util.regex.Pattern;

import org.example.model.exception.ValidationException;

/**
 * Immutable, validated e-mail address (stored in lower case).
 */
public final class Email {

    private static final Pattern FORMAT =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private final String value;

    public Email(String value) {
        String trimmed = Validations.requireNotBlank(value, "email");
        if (!FORMAT.matcher(trimmed).matches()) {
            throw new ValidationException("email format is invalid");
        }
        this.value = trimmed.toLowerCase(Locale.ROOT);
    }

    public String getValue() {
        return value;
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof Email email && value.equals(email.value);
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
