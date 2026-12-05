package org.example.repository;

import java.util.Optional;

import org.example.model.Cart;

/**
 * Storage abstraction for {@link Cart} entities.
 */
public interface CartRepository extends Repository<Cart> {

    /** The cart that belongs to the given customer, if one was created. */
    default Optional<Cart> findByCustomerId(String customerId) {
        return findAll().stream().filter(cart -> cart.isOwnedBy(customerId)).findFirst();
    }
}
