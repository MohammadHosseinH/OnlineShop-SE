package org.example.model;

/**
 * Immutable product rating between {@value #MIN_VALUE} and {@value #MAX_VALUE}.
 */
public final class Rating {

    public static final int MIN_VALUE = 1;
    public static final int MAX_VALUE = 5;

    private final int value;

    public Rating(int value) {
        this.value = Validations.requireInRange(value, MIN_VALUE, MAX_VALUE, "rating");
    }

    public int getValue() {
        return value;
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof Rating rating && value == rating.value;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(value);
    }
}
