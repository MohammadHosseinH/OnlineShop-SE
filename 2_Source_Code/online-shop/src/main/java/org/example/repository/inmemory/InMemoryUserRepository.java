package org.example.repository.inmemory;

import org.example.model.User;
import org.example.repository.UserRepository;

/**
 * In-memory {@link UserRepository}; data lives as long as the application runs.
 */
public class InMemoryUserRepository extends InMemoryRepository<User> implements UserRepository {

    public InMemoryUserRepository() {
        super(User::getId);
    }
}
