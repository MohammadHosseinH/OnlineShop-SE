package org.example.service;

import org.example.model.User;
import org.example.model.exception.AccessDeniedException;

/**
 * Role checks that use cases perform before acting on behalf of a user.
 * Services depend on this small interface instead of a whole user service (ISP, DIP).
 */
public interface AccessGuard {

    /**
     * Returns the user when it is an active customer.
     *
     * @throws AccessDeniedException otherwise
     */
    User requireCustomer(String userId);

    /**
     * Returns the user when it is an active manager.
     *
     * @throws AccessDeniedException otherwise
     */
    User requireManager(String userId);
}
