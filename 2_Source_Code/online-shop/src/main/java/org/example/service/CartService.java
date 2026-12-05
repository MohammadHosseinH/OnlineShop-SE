package org.example.service;

import org.example.model.Cart;
import org.example.repository.CartRepository;

/**
 * Cart use cases of a customer. Carts are stored through the {@link CartRepository} abstraction.
 */
public class CartService {

    private final CartRepository cartRepository;
    private final UserService userService;
    private final ProductService productService;

    public CartService(CartRepository cartRepository, UserService userService,
                       ProductService productService) {
        this.cartRepository = cartRepository;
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
        return cartRepository.findByCustomerId(customerId).orElseGet(() -> {
            Cart cart = new Cart(userService.getById(customerId));
            cartRepository.save(cart);
            return cart;
        });
    }
}
