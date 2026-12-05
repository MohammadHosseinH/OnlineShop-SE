package org.example.service;

import org.example.model.LoginSession;
import org.example.model.User;
import org.example.model.exception.AuthenticationException;
import org.example.repository.LoginSessionRepository;
import org.example.repository.UserRepository;

/**
 * Login, logout and session lookup.
 */
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final LoginSessionRepository sessionRepository;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder,
                       LoginSessionRepository sessionRepository) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.sessionRepository = sessionRepository;
    }

    public LoginSession login(String identifier, String password) {
        User user = userRepository.findByIdentifier(identifier)
                .filter(candidate -> passwordEncoder.matches(password, candidate.getPasswordHash()))
                .orElseThrow(() -> new AuthenticationException("Invalid e-mail/phone or password"));
        if (!user.isActive()) {
            throw new AuthenticationException("This account is deactivated");
        }
        LoginSession session = new LoginSession(user);
        sessionRepository.save(session);
        return session;
    }

    public void logout(String sessionId) {
        getActiveSession(sessionId).end();
    }

    public LoginSession getActiveSession(String sessionId) {
        return sessionRepository.findById(sessionId)
                .filter(LoginSession::isActive)
                .orElseThrow(() -> new AuthenticationException("You are not logged in"));
    }
}
