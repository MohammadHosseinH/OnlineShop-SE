package org.example.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * Salted SHA-256 password encoder. Stored format: {@code salt:hash}.
 */
public class Sha256PasswordEncoder implements PasswordEncoder {

    private static final int SALT_BYTES = 16;
    private static final String SEPARATOR = ":";

    private final SecureRandom random = new SecureRandom();

    @Override
    public String encode(String rawPassword) {
        String salt = generateSalt();
        return salt + SEPARATOR + hash(rawPassword, salt);
    }

    @Override
    public boolean matches(String rawPassword, String encodedPassword) {
        if (rawPassword == null || encodedPassword == null || !encodedPassword.contains(SEPARATOR)) {
            return false;
        }
        String[] parts = encodedPassword.split(SEPARATOR, 2);
        byte[] expected = parts[1].getBytes(StandardCharsets.UTF_8);
        byte[] actual = hash(rawPassword, parts[0]).getBytes(StandardCharsets.UTF_8);
        return MessageDigest.isEqual(expected, actual);
    }

    private String generateSalt() {
        byte[] salt = new byte[SALT_BYTES];
        random.nextBytes(salt);
        return Base64.getEncoder().encodeToString(salt);
    }

    private String hash(String rawPassword, String salt) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashed = digest.digest((salt + rawPassword).getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(hashed);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 is not available", e);
        }
    }
}
