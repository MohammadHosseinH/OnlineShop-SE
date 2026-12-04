package org.example.model;

import java.util.Locale;

/**
 * Immutable, validated search text (not blank, at most {@value #MAX_LENGTH} characters).
 */
public final class SearchPhrase {

    public static final int MAX_LENGTH = 100;

    private final String value;

    public SearchPhrase(String rawValue) {
        String trimmed = Validations.requireNotBlank(rawValue, "search phrase");
        this.value = Validations.requireMaxLength(trimmed, MAX_LENGTH, "search phrase");
    }

    public String getValue() {
        return value;
    }

    public String getNormalizedValue() {
        return value.toLowerCase(Locale.ROOT);
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof SearchPhrase phrase && value.equals(phrase.value);
    }

    @Override
    public int hashCode() {
        return value.hashCode();
    }
}
