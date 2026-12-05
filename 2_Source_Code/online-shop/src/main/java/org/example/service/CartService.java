package org.example.service;

import org.example.model.Cart;
import org.example.model.User;
import org.example.repository.CartRepository;
import org.example.repository.ProductRepository;

/**
 * Cart use cases of a customer. Carts are stored through the {@link CartRepository} abstraction.
 */
public class CartService {

    private final CartRepository cartRepository;
    private final AccessGuard accessGuard;
    private final ProductRepository productRepository;

    public CartService(CartRepository cartRepository, AccessGuard accessGuard,
                       ProductRepository productRepository) {
        this.cartRepository = cartRepository;
        this.accessGuard = accessGuard;
        this.productRepository = productRepository;
    }

    public Cart getCart(String customerId) {
        User customer = accessGuard.requireCustomer(customerId);
        return getOrCreateCart(customer);
    }

    public Cart addToCart(String customerId, String productId, int quantity) {
        Cart cart = getCart(customerId);
        cart.addItem(productRepository.getById(productId), quantity);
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

    private Cart getOrCreateCart(User customer) {
        return cartRepository.findByCustomerId(customer.getId()).orElseGet(() -> {
            Cart cart = new Cart(customer);
            cartRepository.save(cart);
            return cart;
        });
    }
}
