package org.example.service;

/**
 * Port for one-way password encryption.
 */
public interface PasswordEncoder {

    String encode(String rawPassword);

    boolean matches(String rawPassword, String encodedPassword);
}
