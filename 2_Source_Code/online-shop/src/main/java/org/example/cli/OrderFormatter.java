package org.example.cli;

import java.util.stream.Collectors;

import org.example.model.Order;
import org.example.model.OrderItem;
import org.example.model.Payment;
import org.example.service.dto.CheckoutSummary;
import org.example.service.dto.ManagerOrderView;

/**
 * Text for checkout summaries, customer orders and the manager's order views.
 */
public class OrderFormatter {

    private final ConsoleFormatter base;

    public OrderFormatter(ConsoleFormatter base) {
        this.base = base;
    }

    public String formatCheckoutSummary(CheckoutSummary summary) {
        StringBuilder text = new StringBuilder();
        for (OrderItem item : summary.items()) {
            text.append(formatOrderItem(item)).append(System.lineSeparator());
        }
        text.append("Ship to: ").append(summary.shippingAddress().toDisplayString()).append(System.lineSeparator());
        text.append(String.format("Items: %d | Final amount: %s", summary.totalItemCount(),
                base.formatMoney(summary.finalAmount())));
        return text.toString();
    }

    /** Confirmation shown right after an order was placed. */
    public String formatOrderPlaced(Order order) {
        return "Order #" + base.shortId(order.getId()) + " placed. Total: "
                + base.formatMoney(order.getTotalAmount());
    }

    public String formatOrderRow(Order order) {
        return String.format("#%s  %s  %-16s total %s", base.shortId(order.getId()),
                base.formatDate(order.getCreatedAt()), order.getStatus(), base.formatMoney(order.getTotalAmount()));
    }

    public String formatOrderDetails(Order order) {
        StringBuilder text = new StringBuilder();
        text.append(String.format("Order #%s - %s - %s%n", base.shortId(order.getId()),
                order.getStatus(), base.formatDate(order.getCreatedAt())));
        for (OrderItem item : order.getItems()) {
            text.append(formatOrderItem(item)).append(System.lineSeparator());
        }
        text.append("Ship to: ").append(order.getShippingAddress().toDisplayString()).append(System.lineSeparator());
        text.append("Total: ").append(base.formatMoney(order.getTotalAmount()));
        if (!order.getPayments().isEmpty()) {
            text.append(System.lineSeparator()).append("Payments: ").append(order.getPayments().stream()
                    .map(this::formatPayment).collect(Collectors.joining("; ")));
        }
        return text.toString();
    }

    public String formatManagerOrderRow(ManagerOrderView view) {
        return String.format("#%s  %-16s %s  %s", base.shortId(view.orderId()), view.status(),
                base.formatMoney(view.totalAmount()), view.customerName());
    }

    public String formatManagerOrder(ManagerOrderView view) {
        StringBuilder text = new StringBuilder();
        text.append(String.format("Order #%s - %s - %s%nCustomer: %s%n", base.shortId(view.orderId()),
                view.status(), base.formatDate(view.createdAt()), view.customerName()));
        for (OrderItem item : view.items()) {
            text.append(formatOrderItem(item)).append(System.lineSeparator());
        }
        text.append("Ship to: ").append(view.shippingAddress().toDisplayString()).append(System.lineSeparator());
        text.append(String.format("Total: %s | Payment: %s | Reference: %s", base.formatMoney(view.totalAmount()),
                view.paymentStatus() == null ? "NONE" : view.paymentStatus(), view.maskedPaymentReference()));
        return text.toString();
    }

    private String formatOrderItem(OrderItem item) {
        return String.format("  %-28s %s x %d = %s", item.getProductName(), base.formatMoney(item.getUnitPrice()),
                item.getQuantity(), base.formatMoney(item.calculateSubtotal()));
    }

    private String formatPayment(Payment payment) {
        String detail = payment.isSuccessful() ? payment.getMaskedTransactionId() : String.valueOf(payment.getFailureReason());
        return payment.getStatus() + " (" + detail + ")";
    }
}
