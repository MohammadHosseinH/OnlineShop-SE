package org.example.service;

import org.example.model.exception.ValidationException;

/**
 * Accepts every password that has at least a minimum number of characters.
 */
public class MinimumLengthPasswordPolicy implements PasswordPolicy {

    private final int minLength;

    public MinimumLengthPasswordPolicy(int minLength) {
        this.minLength = minLength;
    }

    @Override
    public void validate(String rawPassword) {
        if (rawPassword == null || rawPassword.length() < minLength) {
            throw new ValidationException("password must have at least " + minLength + " characters");
        }
    }
}
