package org.example.service;

import org.example.model.User;
import org.example.model.exception.AccessDeniedException;
import org.example.repository.UserRepository;

/**
 * {@link AccessGuard} based on the role and the active flag of the stored user.
 */
public class RoleBasedAccessGuard implements AccessGuard {

    private final UserRepository userRepository;

    public RoleBasedAccessGuard(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public User requireCustomer(String userId) {
        User user = userRepository.getById(userId);
        if (!user.isCustomer() || !user.isActive()) {
            throw new AccessDeniedException("This action is only available to active customers");
        }
        return user;
    }

    @Override
    public User requireManager(String userId) {
        User user = userRepository.getById(userId);
        if (!user.isManager() || !user.isActive()) {
            throw new AccessDeniedException("This action is only available to managers");
        }
        return user;
    }
}
