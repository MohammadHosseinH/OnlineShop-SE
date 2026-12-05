package org.example.cli;

import java.util.Optional;

import org.example.model.Cart;
import org.example.model.CartItem;
import org.example.model.Product;
import org.example.service.CartService;
import org.example.service.CatalogService;

/**
 * Terminal screens for the shopping cart.
 */
public class CartCli {

    private final ConsoleIO io;
    private final CartService cartService;
    private final CatalogService catalogService;
    private final ProductFormatter productFormatter;
    private final CartFormatter cartFormatter;
    private final SessionContext sessionContext;

    public CartCli(ConsoleIO io, CartService cartService, CatalogService catalogService,
                   ProductFormatter productFormatter, CartFormatter cartFormatter,
                   SessionContext sessionContext) {
        this.io = io;
        this.cartService = cartService;
        this.catalogService = catalogService;
        this.productFormatter = productFormatter;
        this.cartFormatter = cartFormatter;
        this.sessionContext = sessionContext;
    }

    public void addToCart() {
        io.printHeader("Add to cart");
        Optional<Product> chosen = io.chooseFrom("Which product?", catalogService.getActiveProducts(),
                productFormatter::formatProductRow);
        if (chosen.isPresent()) {
            int quantity = io.readInt("Quantity");
            Cart cart = cartService.addToCart(sessionContext.getCurrentUserId(), chosen.get().getId(), quantity);
            io.printSuccess("Added. " + cartFormatter.formatCartTotal(cart));
        }
    }

    public void showCart() {
        io.printHeader("My cart");
        io.printLine(cartFormatter.formatCart(cartService.getCart(sessionContext.getCurrentUserId())));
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
            io.printSuccess("Quantity updated. " + cartFormatter.formatCartTotal(cart));
        }
    }

    private void removeItem() {
        Optional<CartItem> item = chooseCartItem("Which item do you want to remove?");
        if (item.isPresent()) {
            Cart cart = cartService.removeFromCart(sessionContext.getCurrentUserId(),
                    item.get().getProduct().getId());
            io.printSuccess("Item removed. " + cartFormatter.formatCartTotal(cart));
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
        return io.chooseFrom(title, cart.getItems(), cartFormatter::formatCartItemRow);
    }
}
