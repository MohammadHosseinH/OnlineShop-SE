package org.example.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.example.model.exception.BusinessRuleException;
import org.example.model.exception.ResourceNotFoundException;

/**
 * The shopping cart of a customer. There is one item per product; the total is always calculated.
 */
public class Cart {

    private final String id = UUID.randomUUID().toString();
    private final User owner;
    private final List<CartItem> items = new ArrayList<>();

    public Cart(User owner) {
        this.owner = Validations.requireNonNull(owner, "owner");
    }

    /** Adds a new item, or increases the quantity when the product is already in the cart. */
    public void addItem(Product product, int quantity) {
        Validations.requirePositive(quantity, "quantity");
        if (!product.isPurchasable()) {
            throw new BusinessRuleException("'" + product.getName() + "' is not available");
        }
        Optional<CartItem> existing = findItem(product.getId());
        if (existing.isPresent()) {
            existing.get().increaseQuantity(quantity);
        } else {
            items.add(new CartItem(product, quantity));
        }
    }

    public void updateItemQuantity(String productId, int newQuantity) {
        requireItem(productId).changeQuantity(newQuantity);
    }

    public void removeItem(String productId) {
        items.remove(requireItem(productId));
    }

    public void clear() {
        items.clear();
    }

    public Optional<CartItem> findItem(String productId) {
        return items.stream().filter(item -> item.getProduct().getId().equals(productId)).findFirst();
    }

    public Money calculateTotal() {
        Money total = Money.ZERO;
        for (CartItem item : items) {
            total = total.add(item.calculateSubtotal());
        }
        return total;
    }

    public int getTotalItemCount() {
        return items.stream().mapToInt(CartItem::getQuantity).sum();
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }

    public boolean isOwnedBy(String userId) {
        return owner.getId().equals(userId);
    }

    /** Fails when any item became unavailable or exceeds the current stock. */
    public void ensureAllItemsPurchasable() {
        for (CartItem item : items) {
            if (!item.isPurchasable()) {
                throw new BusinessRuleException("'" + item.getProduct().getName()
                        + "' is no longer available in the requested quantity");
            }
        }
    }

    public List<CartItem> getItems() {
        return Collections.unmodifiableList(items);
    }

    public String getId() {
        return id;
    }

    private CartItem requireItem(String productId) {
        return findItem(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product is not in the cart"));
    }
}
