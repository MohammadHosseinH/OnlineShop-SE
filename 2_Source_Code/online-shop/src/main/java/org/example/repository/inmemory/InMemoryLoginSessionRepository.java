package org.example.repository.inmemory;

import org.example.model.LoginSession;
import org.example.repository.LoginSessionRepository;

/**
 * In-memory {@link LoginSessionRepository}; data lives as long as the application runs.
 */
public class InMemoryLoginSessionRepository extends InMemoryRepository<LoginSession> implements LoginSessionRepository {

    public InMemoryLoginSessionRepository() {
        super(LoginSession::getId);
    }
}
