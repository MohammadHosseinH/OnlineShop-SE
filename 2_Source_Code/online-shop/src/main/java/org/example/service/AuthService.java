package org.example.service;

import org.example.model.Email;
import org.example.model.LoginSession;
import org.example.model.PasswordResetToken;
import org.example.model.PhoneNumber;
import org.example.model.User;
import org.example.model.UserRole;
import org.example.model.exception.AuthenticationException;
import org.example.model.exception.ResourceNotFoundException;
import org.example.model.exception.ValidationException;
import org.example.repository.LoginSessionRepository;
import org.example.repository.PasswordResetTokenRepository;
import org.example.service.dto.RegistrationRequest;

/**
 * Registration, login, logout and password recovery.
 */
public class AuthService {

    private static final int MIN_PASSWORD_LENGTH = 8;

    private final UserService userService;
    private final PasswordEncoder passwordEncoder;
    private final LoginSessionRepository sessionRepository;
    private final PasswordResetTokenRepository resetTokenRepository;

    public AuthService(UserService userService, PasswordEncoder passwordEncoder,
                       LoginSessionRepository sessionRepository,
                       PasswordResetTokenRepository resetTokenRepository) {
        this.userService = userService;
        this.passwordEncoder = passwordEncoder;
        this.sessionRepository = sessionRepository;
        this.resetTokenRepository = resetTokenRepository;
    }

    /** Registers a new customer account identified by e-mail and/or phone number. */
    public User register(RegistrationRequest request) {
        validatePassword(request.password());
        Email email = UserService.parseEmail(request.email());
        PhoneNumber phone = UserService.parsePhone(request.phone());
        userService.requireUnique(email, phone, null);
        User user = new User(request.fullName(), email, phone,
                passwordEncoder.encode(request.password()), UserRole.CUSTOMER);
        userService.addUser(user);
        return user;
    }

    public LoginSession login(String identifier, String password) {
        User user = userService.findByIdentifier(identifier)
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

    public PasswordResetToken requestPasswordReset(String identifier) {
        User user = userService.findByIdentifier(identifier)
                .orElseThrow(() -> new ResourceNotFoundException("No account found for this e-mail/phone"));
        PasswordResetToken token = new PasswordResetToken(user);
        resetTokenRepository.save(token);
        return token;
    }

    public void resetPassword(String token, String newPassword) {
        PasswordResetToken resetToken = resetTokenRepository.findById(token)
                .filter(PasswordResetToken::isUsable)
                .orElseThrow(() -> new AuthenticationException(
                        "The reset link is invalid, expired or already used"));
        validatePassword(newPassword);
        userService.changePassword(resetToken.getUser().getId(), passwordEncoder.encode(newPassword));
        resetToken.markUsed();
    }

    public LoginSession getActiveSession(String sessionId) {
        return sessionRepository.findById(sessionId)
                .filter(LoginSession::isActive)
                .orElseThrow(() -> new AuthenticationException("You are not logged in"));
    }

    private void validatePassword(String password) {
        if (password == null || password.length() < MIN_PASSWORD_LENGTH) {
            throw new ValidationException("password must have at least " + MIN_PASSWORD_LENGTH + " characters");
        }
    }
}
