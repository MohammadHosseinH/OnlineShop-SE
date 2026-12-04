package org.example.cli;

import java.util.Optional;

import org.example.model.Cart;
import org.example.model.CartItem;
import org.example.model.Product;
import org.example.service.CartService;
import org.example.service.ProductService;

/**
 * Terminal screens for the shopping cart.
 */
public class CartCli {

    private final ConsoleIO io;
    private final CartService cartService;
    private final ProductService productService;
    private final ConsoleFormatter formatter;
    private final SessionContext sessionContext;

    public CartCli(ConsoleIO io, CartService cartService, ProductService productService,
                   ConsoleFormatter formatter, SessionContext sessionContext) {
        this.io = io;
        this.cartService = cartService;
        this.productService = productService;
        this.formatter = formatter;
        this.sessionContext = sessionContext;
    }

    public void addToCart() {
        io.printHeader("Add to cart");
        Optional<Product> chosen = io.chooseFrom("Which product?", productService.getActiveProducts(),
                formatter::formatProductRow);
        if (chosen.isPresent()) {
            int quantity = io.readInt("Quantity");
            Cart cart = cartService.addToCart(sessionContext.getCurrentUserId(), chosen.get().getId(), quantity);
            io.printSuccess("Added. Cart total: " + formatter.formatMoney(cart.calculateTotal()));
        }
    }

    public void showCart() {
        io.printHeader("My cart");
        io.printLine(formatter.formatCart(cartService.getCart(sessionContext.getCurrentUserId())));
    }

    public void editCart() {
        showCart();
        if (cartService.getCart(sessionContext.getCurrentUserId()).isEmpty()) {
            return;
        }
        io.printLine("1. Change quantity   2. Remove item   3. Clear cart   0. Back");
        switch (io.readLine("Choose")) {
            case "1" -> changeQuantity();
            case "2" -> removeItem();
            case "3" -> clearCart();
            default -> io.printLine("Back to main menu.");
        }
    }

    private void changeQuantity() {
        Optional<CartItem> item = chooseCartItem("Which item?");
        if (item.isPresent()) {
            int quantity = io.readInt("New quantity");
            Cart cart = cartService.updateQuantity(sessionContext.getCurrentUserId(),
                    item.get().getProduct().getId(), quantity);
            io.printSuccess("Quantity updated. Cart total: " + formatter.formatMoney(cart.calculateTotal()));
        }
    }

    private void removeItem() {
        Optional<CartItem> item = chooseCartItem("Which item do you want to remove?");
        if (item.isPresent()) {
            Cart cart = cartService.removeFromCart(sessionContext.getCurrentUserId(),
                    item.get().getProduct().getId());
            io.printSuccess("Item removed. Cart total: " + formatter.formatMoney(cart.calculateTotal()));
        }
    }

    private void clearCart() {
        if (io.readYesNo("Remove every item from the cart?")) {
            cartService.clearCart(sessionContext.getCurrentUserId());
            io.printSuccess("Cart cleared.");
        }
    }

    private Optional<CartItem> chooseCartItem(String title) {
        Cart cart = cartService.getCart(sessionContext.getCurrentUserId());
        return io.chooseFrom(title, cart.getItems(),
                item -> item.getProduct().getName() + " x " + item.getQuantity());
    }
}
