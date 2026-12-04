package org.example.service;

import java.util.HashMap;
import java.util.Map;

import org.example.model.Cart;

/**
 * Cart use cases of a customer. Carts are stored per customer id.
 */
public class CartService {

    private final Map<String, Cart> carts = new HashMap<>();
    private final UserService userService;
    private final ProductService productService;

    public CartService(UserService userService, ProductService productService) {
        this.userService = userService;
        this.productService = productService;
    }

    public Cart getCart(String customerId) {
        userService.requireCustomer(customerId);
        return getOrCreateCart(customerId);
    }

    public Cart addToCart(String customerId, String productId, int quantity) {
        Cart cart = getCart(customerId);
        cart.addItem(productService.getById(productId), quantity);
        return cart;
    }

    public Cart updateQuantity(String customerId, String productId, int quantity) {
        Cart cart = getCart(customerId);
        cart.updateItemQuantity(productId, quantity);
        return cart;
    }

    public Cart removeFromCart(String customerId, String productId) {
        Cart cart = getCart(customerId);
        cart.removeItem(productId);
        return cart;
    }

    public Cart clearCart(String customerId) {
        Cart cart = getCart(customerId);
        cart.clear();
        return cart;
    }

    private Cart getOrCreateCart(String customerId) {
        return carts.computeIfAbsent(customerId, id -> new Cart(userService.getById(id)));
    }
}
