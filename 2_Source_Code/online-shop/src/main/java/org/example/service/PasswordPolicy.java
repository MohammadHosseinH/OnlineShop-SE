package org.example.service;

import org.example.model.exception.ValidationException;

/**
 * Rules a new password must satisfy. New rules are added by new implementations,
 * without changing the services that use the policy (OCP).
 */
public interface PasswordPolicy {

    /**
     * @throws ValidationException when the password is not acceptable
     */
    void validate(String rawPassword);
}
