package org.example.repository;

import org.example.model.Order;
import org.example.model.exception.ResourceNotFoundException;

/**
 * Storage abstraction for {@link Order} entities.
 */
public interface OrderRepository extends Repository<Order> {

    /** Returns the order or fails with {@link ResourceNotFoundException}. */
    default Order getById(String orderId) {
        return findById(orderId).orElseThrow(() -> new ResourceNotFoundException("Order not found"));
    }
}
