package org.example.cli;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.stream.Collectors;

import org.example.model.Address;
import org.example.model.Cart;
import org.example.model.CartItem;
import org.example.model.Money;
import org.example.model.Order;
import org.example.model.OrderItem;
import org.example.model.Payment;
import org.example.model.Product;
import org.example.model.Review;
import org.example.model.StockChangeLog;
import org.example.model.User;
import org.example.service.dto.CheckoutSummary;
import org.example.service.dto.ManagerOrderView;

/**
 * Turns model objects into text for the terminal. Never prints password data.
 */
public class ConsoleFormatter {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static final int SHORT_ID_LENGTH = 8;

    public String formatMoney(Money money) {
        return money.toString();
    }

    public String formatProfile(User user) {
        return String.format("Name:    %s%nE-mail:  %s%nPhone:   %s%nRole:    %s%nMember since: %s%nAddresses: %d",
                user.getFullName().isBlank() ? "(not set)" : user.getFullName(),
                user.getEmail() == null ? "(not set)" : user.getEmail(),
                user.getPhone() == null ? "(not set)" : user.getPhone(),
                user.getRole(), formatDate(user.getCreatedAt()), user.getAddresses().size());
    }

    public String formatAddress(Address address) {
        return String.format("%s%s: %s", address.getTitle(), address.isDefault() ? " [default]" : "",
                address.getDetails().toDisplayString());
    }

    public String formatProductRow(Product product) {
        String stock = product.getStockQuantity() > 0 ? "in stock: " + product.getStockQuantity() : "OUT OF STOCK";
        String status = product.isActive() ? "" : " [inactive]";
        return String.format("%-28s %10s   %-16s %s%s", product.getName(), formatMoney(product.getPrice()),
                stock, formatRating(product), status);
    }

    public String formatProductDetails(Product product) {
        return String.format("%s%nCategory: %s%nBrand:    %s%nPrice:    %s%nStock:    %d%nRating:   %s%nSold:     %d%n"
                        + "Images:   %s%nDescription: %s",
                product.getName(), product.getCategory().getName(),
                product.getBrand().isBlank() ? "-" : product.getBrand(),
                formatMoney(product.getPrice()), product.getStockQuantity(), formatRating(product),
                product.getSalesCount(),
                product.getDetails().getImageUrls().isEmpty() ? "-" : String.join(", ", product.getDetails().getImageUrls()),
                product.getDetails().getDescription().isBlank() ? "-" : product.getDetails().getDescription());
    }

    public String formatReview(Review review) {
        return String.format("%s - %d/5 (%s): %s", review.getAuthorDisplayName(),
                review.getRating().getValue(), formatDate(review.getCreatedAt()), review.getText());
    }

    public String formatCart(Cart cart) {
        if (cart.isEmpty()) {
            return "Your cart is empty.";
        }
        StringBuilder text = new StringBuilder();
        for (CartItem item : cart.getItems()) {
            text.append(String.format("  %-28s %s x %d = %s%n", item.getProduct().getName(),
                    formatMoney(item.getProduct().getPrice()), item.getQuantity(),
                    formatMoney(item.calculateSubtotal())));
        }
        text.append(String.format("Items: %d | Total: %s", cart.getTotalItemCount(), formatMoney(cart.calculateTotal())));
        return text.toString();
    }

    public String formatCheckoutSummary(CheckoutSummary summary) {
        StringBuilder text = new StringBuilder();
        for (OrderItem item : summary.items()) {
            text.append(formatOrderItem(item)).append(System.lineSeparator());
        }
        text.append("Ship to: ").append(summary.shippingAddress().toDisplayString()).append(System.lineSeparator());
        text.append(String.format("Items: %d | Final amount: %s", summary.totalItemCount(),
                formatMoney(summary.finalAmount())));
        return text.toString();
    }

    public String formatOrderRow(Order order) {
        return String.format("#%s  %s  %-16s total %s", shortId(order.getId()),
                formatDate(order.getCreatedAt()), order.getStatus(), formatMoney(order.getTotalAmount()));
    }

    public String formatOrderDetails(Order order) {
        StringBuilder text = new StringBuilder();
        text.append(String.format("Order #%s - %s - %s%n", shortId(order.getId()),
                order.getStatus(), formatDate(order.getCreatedAt())));
        for (OrderItem item : order.getItems()) {
            text.append(formatOrderItem(item)).append(System.lineSeparator());
        }
        text.append("Ship to: ").append(order.getShippingAddress().toDisplayString()).append(System.lineSeparator());
        text.append("Total: ").append(formatMoney(order.getTotalAmount()));
        if (!order.getPayments().isEmpty()) {
            text.append(System.lineSeparator()).append("Payments: ").append(order.getPayments().stream()
                    .map(this::formatPayment).collect(Collectors.joining("; ")));
        }
        return text.toString();
    }

    public String formatManagerOrder(ManagerOrderView view) {
        StringBuilder text = new StringBuilder();
        text.append(String.format("Order #%s - %s - %s%nCustomer: %s%n", shortId(view.orderId()),
                view.status(), formatDate(view.createdAt()), view.customerName()));
        for (OrderItem item : view.items()) {
            text.append(formatOrderItem(item)).append(System.lineSeparator());
        }
        text.append("Ship to: ").append(view.shippingAddress().toDisplayString()).append(System.lineSeparator());
        text.append(String.format("Total: %s | Payment: %s | Reference: %s", formatMoney(view.totalAmount()),
                view.paymentStatus() == null ? "NONE" : view.paymentStatus(), view.maskedPaymentReference()));
        return text.toString();
    }

    public String formatStockLog(StockChangeLog log) {
        return String.format("%s  %s: %d -> %d (%+d) by %s", formatDate(log.getChangedAt()),
                log.getReason(), log.getPreviousLevel(), log.getNewLevel(), log.getDelta(), actorLabel(log.getChangedBy()));
    }

    /** First characters of an id, enough for a human to recognise an order. */
    public String shortId(String id) {
        return id.substring(0, Math.min(SHORT_ID_LENGTH, id.length()));
    }

    private String actorLabel(String actorId) {
        return "SYSTEM".equals(actorId) ? actorId : "manager " + shortId(actorId);
    }

    private String formatOrderItem(OrderItem item) {
        return String.format("  %-28s %s x %d = %s", item.getProductName(), formatMoney(item.getUnitPrice()),
                item.getQuantity(), formatMoney(item.calculateSubtotal()));
    }

    private String formatPayment(Payment payment) {
        String detail = payment.isSuccessful() ? payment.getMaskedTransactionId() : String.valueOf(payment.getFailureReason());
        return payment.getStatus() + " (" + detail + ")";
    }

    private String formatRating(Product product) {
        return product.getReviewCount() == 0
                ? "no ratings"
                : String.format("%.1f/5 (%d)", product.getAverageRating(), product.getReviewCount());
    }

    private String formatDate(LocalDateTime dateTime) {
        return DATE_FORMAT.format(dateTime);
    }
}
