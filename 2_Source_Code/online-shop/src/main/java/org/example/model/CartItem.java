package org.example.model;

import org.example.model.exception.BusinessRuleException;

/**
 * One product line of a cart. Invariant: 1 <= quantity <= available stock.
 */
public class CartItem {

    private final Product product;
    private int quantity;

    public CartItem(Product product, int quantity) {
        this.product = Validations.requireNonNull(product, "product");
        this.quantity = requireValidQuantity(quantity);
    }

    public void increaseQuantity(int amount) {
        changeQuantity(quantity + Validations.requirePositive(amount, "amount"));
    }

    public void changeQuantity(int newQuantity) {
        this.quantity = requireValidQuantity(newQuantity);
    }

    public Money calculateSubtotal() {
        return product.getPrice().multiply(quantity);
    }

    public boolean isPurchasable() {
        return product.isPurchasable() && product.hasEnoughStock(quantity);
    }

    public Product getProduct() {
        return product;
    }

    public int getQuantity() {
        return quantity;
    }

    private int requireValidQuantity(int requested) {
        Validations.requirePositive(requested, "quantity");
        if (!product.hasEnoughStock(requested)) {
            throw new BusinessRuleException("Only " + product.getStockQuantity()
                    + " unit(s) of '" + product.getName() + "' are in stock");
        }
        return requested;
    }
}
