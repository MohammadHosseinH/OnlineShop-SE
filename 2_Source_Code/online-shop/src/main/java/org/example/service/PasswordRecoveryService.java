package org.example.service;

import org.example.model.PasswordResetToken;
import org.example.model.User;
import org.example.model.exception.AuthenticationException;
import org.example.model.exception.ResourceNotFoundException;
import org.example.repository.PasswordResetTokenRepository;
import org.example.repository.UserRepository;

/**
 * Password recovery through single-use reset tokens.
 */
public class PasswordRecoveryService {

    private final UserRepository userRepository;
    private final PasswordResetTokenRepository resetTokenRepository;
    private final PasswordPolicy passwordPolicy;
    private final PasswordEncoder passwordEncoder;

    public PasswordRecoveryService(UserRepository userRepository,
                                   PasswordResetTokenRepository resetTokenRepository,
                                   PasswordPolicy passwordPolicy, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.resetTokenRepository = resetTokenRepository;
        this.passwordPolicy = passwordPolicy;
        this.passwordEncoder = passwordEncoder;
    }

    public PasswordResetToken requestPasswordReset(String identifier) {
        User user = userRepository.findByIdentifier(identifier)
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
        passwordPolicy.validate(newPassword);
        userRepository.getById(resetToken.getUser().getId())
                .changePasswordHash(passwordEncoder.encode(newPassword));
        resetToken.markUsed();
    }
}
