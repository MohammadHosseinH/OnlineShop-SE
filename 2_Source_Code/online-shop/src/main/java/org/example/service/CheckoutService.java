package org.example.service;

import java.util.List;

import org.example.model.Address;
import org.example.model.Cart;
import org.example.model.Order;
import org.example.model.OrderItem;
import org.example.model.User;
import org.example.model.exception.BusinessRuleException;
import org.example.repository.OrderRepository;
import org.example.service.dto.CheckoutSummary;

/**
 * Turns the customer's cart into an order.
 */
public class CheckoutService {

    private final OrderRepository orderRepository;
    private final AccessGuard accessGuard;
    private final CartService cartService;
    private final AddressService addressService;

    public CheckoutService(OrderRepository orderRepository, AccessGuard accessGuard,
                           CartService cartService, AddressService addressService) {
        this.orderRepository = orderRepository;
        this.accessGuard = accessGuard;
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
        User customer = accessGuard.requireCustomer(customerId);
        CheckoutSummary summary = previewCheckout(customerId, addressId);
        Order order = new Order(customer, summary.items(), summary.shippingAddress());
        orderRepository.save(order);
        cartService.clearCart(customerId);
        return order;
    }

    private void validateCheckout(Cart cart) {
        if (cart.isEmpty()) {
            throw new BusinessRuleException("Your cart is empty");
        }
        cart.ensureAllItemsPurchasable();
    }
}
