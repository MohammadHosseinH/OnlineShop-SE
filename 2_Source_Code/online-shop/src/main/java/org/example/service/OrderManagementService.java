package org.example.service;

import java.util.List;

import org.example.model.Order;
import org.example.model.OrderStatus;
import org.example.model.Payment;
import org.example.model.PaymentStatus;
import org.example.repository.OrderRepository;
import org.example.service.dto.ManagerOrderView;

/**
 * Manager view of all orders; sensitive payment data is masked.
 */
public class OrderManagementService {

    private static final String NO_PAYMENT_REFERENCE = "-";

    private final OrderRepository orderRepository;
    private final AccessGuard accessGuard;

    public OrderManagementService(OrderRepository orderRepository, AccessGuard accessGuard) {
        this.orderRepository = orderRepository;
        this.accessGuard = accessGuard;
    }

    public List<ManagerOrderView> getAllOrders(String managerId) {
        accessGuard.requireManager(managerId);
        return orderRepository.findAll().stream().map(this::toManagerView).toList();
    }

    public List<ManagerOrderView> filterOrdersByStatus(String managerId, OrderStatus status) {
        accessGuard.requireManager(managerId);
        return orderRepository.findAll().stream()
                .filter(order -> order.getStatus() == status)
                .map(this::toManagerView)
                .toList();
    }

    private ManagerOrderView toManagerView(Order order) {
        PaymentStatus paymentStatus = order.getLatestPayment().map(Payment::getStatus).orElse(null);
        String maskedReference = order.getLatestPayment()
                .map(Payment::getMaskedTransactionId)
                .orElse(NO_PAYMENT_REFERENCE);
        return new ManagerOrderView(order.getId(), orderCustomerName(order), order.getItems(),
                order.getShippingAddress(), order.getTotalAmount(), order.getStatus(),
                order.getCreatedAt(), paymentStatus, maskedReference);
    }

    private String orderCustomerName(Order order) {
        String name = order.getCustomer().getFullName();
        return name.isBlank() ? "(no name)" : name;
    }
}
