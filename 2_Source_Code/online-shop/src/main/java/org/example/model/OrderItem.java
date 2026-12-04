package org.example.model;

import java.util.Objects;

/**
 * Immutable snapshot of a purchased product (name and unit price at order time).
 */
public final class OrderItem {

    private final String productId;
    private final String productName;
    private final Money unitPrice;
    private final int quantity;

    public OrderItem(String productId, String productName, Money unitPrice, int quantity) {
        this.productId = Validations.requireNotBlank(productId, "product id");
        this.productName = Validations.requireNotBlank(productName, "product name");
        this.unitPrice = Validations.requireNonNull(unitPrice, "unit price");
        this.quantity = Validations.requirePositive(quantity, "quantity");
    }

    public static OrderItem fromCartItem(CartItem cartItem) {
        Product product = cartItem.getProduct();
        return new OrderItem(product.getId(), product.getName(), product.getPrice(),
                cartItem.getQuantity());
    }

    public Money calculateSubtotal() {
        return unitPrice.multiply(quantity);
    }

    public String getProductId() {
        return productId;
    }

    public String getProductName() {
        return productName;
    }

    public Money getUnitPrice() {
        return unitPrice;
    }

    public int getQuantity() {
        return quantity;
    }

    @Override
    public boolean equals(Object other) {
        if (!(other instanceof OrderItem that)) {
            return false;
        }
        return quantity == that.quantity && productId.equals(that.productId)
                && productName.equals(that.productName) && unitPrice.equals(that.unitPrice);
    }

    @Override
    public int hashCode() {
        return Objects.hash(productId, productName, unitPrice, quantity);
    }
}
