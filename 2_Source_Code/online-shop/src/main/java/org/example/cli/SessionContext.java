package org.example.cli;

import org.example.model.LoginSession;
import org.example.model.User;
import org.example.model.exception.AuthenticationException;

/**
 * Remembers who is logged in during the terminal session.
 */
public class SessionContext {

    private LoginSession currentSession;

    public void start(LoginSession session) {
        this.currentSession = session;
    }

    public void end() {
        this.currentSession = null;
    }

    public boolean isLoggedIn() {
        return currentSession != null && currentSession.isActive();
    }

    public boolean isManager() {
        return isLoggedIn() && currentSession.getUser().isManager();
    }

    public User getCurrentUser() {
        if (!isLoggedIn()) {
            throw new AuthenticationException("You are not logged in");
        }
        return currentSession.getUser();
    }

    public String getCurrentUserId() {
        return getCurrentUser().getId();
    }

    public String getSessionId() {
        if (!isLoggedIn()) {
            throw new AuthenticationException("You are not logged in");
        }
        return currentSession.getId();
    }
}
