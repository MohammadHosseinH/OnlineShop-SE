package org.example.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.example.model.exception.BusinessRuleException;

/**
 * A placed order. Life-cycle: PENDING_PAYMENT -> PAID | PAYMENT_FAILED;
 * PAYMENT_FAILED -> PAID | PAYMENT_FAILED; PAID is final.
 */
public class Order {

    private final String id = UUID.randomUUID().toString();
    private final User customer;
    private final List<OrderItem> items;
    private final AddressDetails shippingAddress;
    private final Money totalAmount;
    private OrderStatus status = OrderStatus.PENDING_PAYMENT;
    private final LocalDateTime createdAt = LocalDateTime.now();
    private LocalDateTime paidAt;
    private final List<Payment> payments = new ArrayList<>();

    public Order(User customer, List<OrderItem> items, AddressDetails shippingAddress) {
        this.customer = Validations.requireNonNull(customer, "customer");
        Validations.requireNonNull(items, "items");
        if (items.isEmpty()) {
            throw new BusinessRuleException("An order needs at least one item");
        }
        this.items = List.copyOf(items);
        this.shippingAddress = Validations.requireNonNull(shippingAddress, "shipping address");
        this.totalAmount = calculateTotal(this.items);
    }

    public boolean canBePaid() {
        return status != OrderStatus.PAID;
    }

    public boolean isPaid() {
        return status == OrderStatus.PAID;
    }

    public void addPayment(Payment payment) {
        payments.add(Validations.requireNonNull(payment, "payment"));
    }

    public void markAsPaid() {
        requireNotPaid();
        this.status = OrderStatus.PAID;
        this.paidAt = LocalDateTime.now();
    }

    public void markPaymentFailed() {
        requireNotPaid();
        this.status = OrderStatus.PAYMENT_FAILED;
    }

    public boolean isOwnedBy(String userId) {
        return customer.getId().equals(userId);
    }

    public boolean containsProduct(String productId) {
        return items.stream().anyMatch(item -> item.getProductId().equals(productId));
    }

    public Optional<Payment> getLatestPayment() {
        return payments.isEmpty()
                ? Optional.empty()
                : Optional.of(payments.get(payments.size() - 1));
    }

    public List<OrderItem> getItems() {
        return items;
    }

    public List<Payment> getPayments() {
        return Collections.unmodifiableList(payments);
    }

    public String getId() {
        return id;
    }

    public User getCustomer() {
        return customer;
    }

    public AddressDetails getShippingAddress() {
        return shippingAddress;
    }

    public Money getTotalAmount() {
        return totalAmount;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getPaidAt() {
        return paidAt;
    }

    private void requireNotPaid() {
        if (status == OrderStatus.PAID) {
            throw new BusinessRuleException("Order is already paid");
        }
    }

    private Money calculateTotal(List<OrderItem> orderItems) {
        Money total = Money.ZERO;
        for (OrderItem item : orderItems) {
            total = total.add(item.calculateSubtotal());
        }
        return total;
    }
}
