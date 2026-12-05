package org.example.repository.inmemory;

import org.example.model.Cart;
import org.example.repository.CartRepository;

/**
 * In-memory {@link CartRepository}; data lives as long as the application runs.
 */
public class InMemoryCartRepository extends InMemoryRepository<Cart> implements CartRepository {

    public InMemoryCartRepository() {
        super(Cart::getId);
    }
}
