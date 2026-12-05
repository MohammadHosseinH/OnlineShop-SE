package org.example.service;

import java.util.Comparator;
import java.util.List;

import org.example.model.Order;
import org.example.model.exception.AccessDeniedException;
import org.example.repository.OrderRepository;

/**
 * Order history of a customer.
 */
public class OrderService {

    private final OrderRepository orderRepository;
    private final AccessGuard accessGuard;

    public OrderService(OrderRepository orderRepository, AccessGuard accessGuard) {
        this.orderRepository = orderRepository;
        this.accessGuard = accessGuard;
    }

    public List<Order> getCustomerOrders(String customerId) {
        accessGuard.requireCustomer(customerId);
        return orderRepository.findAll().stream()
                .filter(order -> order.isOwnedBy(customerId))
                .sorted(Comparator.comparing(Order::getCreatedAt).reversed())
                .toList();
    }

    public Order getOrderDetails(String customerId, String orderId) {
        accessGuard.requireCustomer(customerId);
        Order order = orderRepository.getById(orderId);
        if (!order.isOwnedBy(customerId)) {
            throw new AccessDeniedException("This order belongs to another customer");
        }
        return order;
    }

    /** True when the customer has a paid order containing the product. */
    public boolean hasCustomerPurchased(String customerId, String productId) {
        return orderRepository.findAll().stream().anyMatch(order -> order.isOwnedBy(customerId)
                && order.isPaid() && order.containsProduct(productId));
    }
}
