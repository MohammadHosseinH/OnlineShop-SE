package org.example.repository.inmemory;

import org.example.model.PasswordResetToken;
import org.example.repository.PasswordResetTokenRepository;

/**
 * In-memory {@link PasswordResetTokenRepository}; data lives as long as the application runs.
 */
public class InMemoryPasswordResetTokenRepository extends InMemoryRepository<PasswordResetToken> implements PasswordResetTokenRepository {

    public InMemoryPasswordResetTokenRepository() {
        super(PasswordResetToken::getToken);
    }
}
