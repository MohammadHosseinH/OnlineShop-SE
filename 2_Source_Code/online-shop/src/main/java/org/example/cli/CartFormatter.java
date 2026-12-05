package org.example.cli;

import org.example.model.Cart;
import org.example.model.CartItem;

/**
 * Text for the shopping cart.
 */
public class CartFormatter {

    private final ConsoleFormatter base;

    public CartFormatter(ConsoleFormatter base) {
        this.base = base;
    }

    public String formatCart(Cart cart) {
        if (cart.isEmpty()) {
            return "Your cart is empty.";
        }
        StringBuilder text = new StringBuilder();
        for (CartItem item : cart.getItems()) {
            text.append(String.format("  %-28s %s x %d = %s%n", item.getProduct().getName(),
                    base.formatMoney(item.getProduct().getPrice()), item.getQuantity(),
                    base.formatMoney(item.calculateSubtotal())));
        }
        text.append(String.format("Items: %d | Total: %s", cart.getTotalItemCount(),
                base.formatMoney(cart.calculateTotal())));
        return text.toString();
    }

    /** Short line used when the customer picks an item of the cart. */
    public String formatCartItemRow(CartItem item) {
        return item.getProduct().getName() + " x " + item.getQuantity();
    }

    /** Confirmation shown after a cart change, e.g. "Added. Cart total: 12.50". */
    public String formatCartTotal(Cart cart) {
        return "Cart total: " + base.formatMoney(cart.calculateTotal());
    }
}
