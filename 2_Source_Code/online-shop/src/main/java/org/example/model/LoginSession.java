package org.example.model;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * A period during which a user is logged in.
 */
public class LoginSession {

    private final String id = UUID.randomUUID().toString();
    private final User user;
    private final LocalDateTime startedAt = LocalDateTime.now();
    private LocalDateTime endedAt;
    private boolean active = true;

    public LoginSession(User user) {
        this.user = Validations.requireNonNull(user, "user");
    }

    public void end() {
        this.active = false;
        this.endedAt = LocalDateTime.now();
    }

    public boolean isActive() {
        return active;
    }

    public User getUser() {
        return user;
    }

    public String getId() {
        return id;
    }

    public LocalDateTime getStartedAt() {
        return startedAt;
    }

    public LocalDateTime getEndedAt() {
        return endedAt;
    }
}
