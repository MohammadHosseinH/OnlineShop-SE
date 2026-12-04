package org.example.service;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.example.model.Address;
import org.example.model.Cart;
import org.example.model.Order;
import org.example.model.OrderItem;
import org.example.model.OrderStatus;
import org.example.model.Payment;
import org.example.model.PaymentStatus;
import org.example.model.User;
import org.example.model.exception.AccessDeniedException;
import org.example.model.exception.BusinessRuleException;
import org.example.model.exception.ResourceNotFoundException;
import org.example.service.dto.CheckoutSummary;
import org.example.service.dto.ManagerOrderView;

/**
 * Owns the in-memory order store: checkout, order history and order management.
 */
public class OrderService {

    private static final String NO_PAYMENT_REFERENCE = "-";

    private final Map<String, Order> orders = new LinkedHashMap<>();
    private final UserService userService;
    private final CartService cartService;
    private final AddressService addressService;

    public OrderService(UserService userService, CartService cartService, AddressService addressService) {
        this.userService = userService;
        this.cartService = cartService;
        this.addressService = addressService;
    }

    /** Validates the cart and builds the summary the customer reviews before ordering. */
    public CheckoutSummary previewCheckout(String customerId, String addressId) {
        Cart cart = cartService.getCart(customerId);
        validateCheckout(cart);
        Address address = addressService.getAddress(customerId, addressId);
        List<OrderItem> items = cart.getItems().stream().map(OrderItem::fromCartItem).toList();
        return new CheckoutSummary(items, address.getDetails(), cart.getTotalItemCount(),
                cart.calculateTotal());
    }

    /** Creates an unpaid order from the cart and empties the cart. */
    public Order placeOrder(String customerId, String addressId) {
        User customer = userService.requireCustomer(customerId);
        CheckoutSummary summary = previewCheckout(customerId, addressId);
        Order order = new Order(customer, summary.items(), summary.shippingAddress());
        orders.put(order.getId(), order);
        cartService.clearCart(customerId);
        return order;
    }

    public List<Order> getCustomerOrders(String customerId) {
        userService.requireCustomer(customerId);
        return orders.values().stream()
                .filter(order -> order.isOwnedBy(customerId))
                .sorted(Comparator.comparing(Order::getCreatedAt).reversed())
                .toList();
    }

    public Order getOrderDetails(String customerId, String orderId) {
        userService.requireCustomer(customerId);
        Order order = getById(orderId);
        if (!order.isOwnedBy(customerId)) {
            throw new AccessDeniedException("This order belongs to another customer");
        }
        return order;
    }

    public List<ManagerOrderView> getAllOrders(String managerId) {
        userService.requireManager(managerId);
        return orders.values().stream().map(this::toManagerView).toList();
    }

    public List<ManagerOrderView> filterOrdersByStatus(String managerId, OrderStatus status) {
        userService.requireManager(managerId);
        return orders.values().stream()
                .filter(order -> order.getStatus() == status)
                .map(this::toManagerView)
                .toList();
    }

    /** True when the customer has a paid order containing the product. */
    public boolean hasCustomerPurchased(String customerId, String productId) {
        return orders.values().stream().anyMatch(order -> order.isOwnedBy(customerId)
                && order.isPaid() && order.containsProduct(productId));
    }

    public Order getById(String orderId) {
        Order order = orders.get(orderId);
        if (order == null) {
            throw new ResourceNotFoundException("Order not found");
        }
        return order;
    }

    private void validateCheckout(Cart cart) {
        if (cart.isEmpty()) {
            throw new BusinessRuleException("Your cart is empty");
        }
        cart.ensureAllItemsPurchasable();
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
