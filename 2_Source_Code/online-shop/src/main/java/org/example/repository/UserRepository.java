package org.example.repository;

import java.util.Optional;

import org.example.model.User;
import org.example.model.exception.ResourceNotFoundException;

/**
 * Storage abstraction for {@link User} entities.
 */
public interface UserRepository extends Repository<User> {

    /** Returns the user or fails with {@link ResourceNotFoundException}. */
    default User getById(String userId) {
        return findById(userId).orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    /** Finds the user whose e-mail address or phone number equals the identifier. */
    default Optional<User> findByIdentifier(String identifier) {
        return findAll().stream().filter(user -> user.matchesIdentifier(identifier)).findFirst();
    }
}
