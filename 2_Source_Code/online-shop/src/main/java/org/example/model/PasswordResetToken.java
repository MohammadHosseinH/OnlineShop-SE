package org.example.model;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Single-use, time-limited token behind a password-recovery link.
 */
public class PasswordResetToken {

    public static final int VALIDITY_MINUTES = 30;

    private final String token = UUID.randomUUID().toString();
    private final User user;
    private final LocalDateTime expiresAt = LocalDateTime.now().plusMinutes(VALIDITY_MINUTES);
    private boolean used;

    public PasswordResetToken(User user) {
        this.user = Validations.requireNonNull(user, "user");
    }

    public boolean isExpired() {
        return LocalDateTime.now().isAfter(expiresAt);
    }

    public boolean isUsable() {
        return !used && !isExpired();
    }

    public void markUsed() {
        this.used = true;
    }

    public String getToken() {
        return token;
    }

    public User getUser() {
        return user;
    }
}
