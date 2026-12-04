package org.example.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

import org.example.model.exception.BusinessRuleException;

/**
 * A product of the shop. Invariants: stock is never negative; an inactive product
 * is hidden from customers and cannot be bought.
 */
public class Product {

    private final String id = UUID.randomUUID().toString();
    private ProductDetails details;
    private Category category;
    private int stockQuantity;
    private boolean active = true;
    private int salesCount;
    private final LocalDateTime createdAt = LocalDateTime.now();
    private final List<Review> reviews = new ArrayList<>();

    public Product(ProductDetails details, Category category, int stockQuantity) {
        this.details = Validations.requireNonNull(details, "product details");
        this.category = Validations.requireNonNull(category, "category");
        this.stockQuantity = Validations.requireNonNegative(stockQuantity, "stock quantity");
    }

    public void updateDetails(ProductDetails details) {
        this.details = Validations.requireNonNull(details, "product details");
    }

    public void changeCategory(Category category) {
        this.category = Validations.requireNonNull(category, "category");
    }

    public void activate() {
        this.active = true;
    }

    public void deactivate() {
        this.active = false;
    }

    public boolean isActive() {
        return active;
    }

    public boolean isPurchasable() {
        return active && stockQuantity > 0;
    }

    public boolean hasEnoughStock(int quantity) {
        return stockQuantity >= quantity;
    }

    /** Adds (positive) or removes (negative) stock; the result must stay >= 0. */
    public void adjustStock(int delta) {
        int newLevel = stockQuantity + delta;
        if (newLevel < 0) {
            throw new BusinessRuleException("Stock cannot become negative (current stock: "
                    + stockQuantity + ")");
        }
        this.stockQuantity = newLevel;
    }

    public void increaseSalesCount(int quantity) {
        this.salesCount += Validations.requirePositive(quantity, "quantity");
    }

    public void addReview(Review review) {
        reviews.add(Validations.requireNonNull(review, "review"));
    }

    /** Derived value: mean of all review ratings, 0 when there is no review. */
    public double getAverageRating() {
        return reviews.stream().mapToInt(review -> review.getRating().getValue()).average().orElse(0.0);
    }

    public int getReviewCount() {
        return reviews.size();
    }

    public boolean matchesKeyword(String keyword) {
        return details.containsKeyword(keyword);
    }

    public String getName() {
        return details.getName();
    }

    public Money getPrice() {
        return details.getPrice();
    }

    public String getBrand() {
        return details.getBrand();
    }

    public List<Review> getReviews() {
        return Collections.unmodifiableList(reviews);
    }

    public String getId() {
        return id;
    }

    public ProductDetails getDetails() {
        return details;
    }

    public Category getCategory() {
        return category;
    }

    public int getStockQuantity() {
        return stockQuantity;
    }

    public int getSalesCount() {
        return salesCount;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
