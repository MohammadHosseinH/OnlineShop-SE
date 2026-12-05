package org.example.repository.inmemory;

import org.example.model.Order;
import org.example.repository.OrderRepository;

/**
 * In-memory {@link OrderRepository}; data lives as long as the application runs.
 */
public class InMemoryOrderRepository extends InMemoryRepository<Order> implements OrderRepository {

    public InMemoryOrderRepository() {
        super(Order::getId);
    }
}
