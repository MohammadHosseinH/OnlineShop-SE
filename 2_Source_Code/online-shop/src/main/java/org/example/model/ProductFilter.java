package org.example.model;

import org.example.model.exception.ValidationException;

/**
 * Immutable set of optional product filters. Create it with {@link #builder()}.
 */
public final class ProductFilter {

    private final String categoryId;
    private final Money minPrice;
    private final Money maxPrice;
    private final String brand;
    private final Double minRating;
    private final boolean inStockOnly;

    private ProductFilter(Builder builder) {
        this.categoryId = builder.categoryId;
        this.minPrice = builder.minPrice;
        this.maxPrice = builder.maxPrice;
        this.brand = builder.brand;
        this.minRating = builder.minRating;
        this.inStockOnly = builder.inStockOnly;
        validate();
    }

    public static Builder builder() {
        return new Builder();
    }

    /** A filter that accepts every product. */
    public static ProductFilter none() {
        return builder().build();
    }

    public boolean matches(Product product) {
        return matchesCategory(product) && matchesPrice(product) && matchesBrand(product)
                && matchesRating(product) && matchesStock(product);
    }

    public String getCategoryId() {
        return categoryId;
    }

    private boolean matchesCategory(Product product) {
        return categoryId == null || categoryId.equals(product.getCategory().getId());
    }

    private boolean matchesPrice(Product product) {
        Money price = product.getPrice();
        boolean aboveMin = minPrice == null || !minPrice.isGreaterThan(price);
        boolean belowMax = maxPrice == null || !price.isGreaterThan(maxPrice);
        return aboveMin && belowMax;
    }

    private boolean matchesBrand(Product product) {
        return brand == null || brand.equalsIgnoreCase(product.getBrand());
    }

    private boolean matchesRating(Product product) {
        return minRating == null || product.getAverageRating() >= minRating;
    }

    private boolean matchesStock(Product product) {
        return !inStockOnly || product.hasEnoughStock(1);
    }

    private void validate() {
        if (minPrice != null && maxPrice != null && minPrice.isGreaterThan(maxPrice)) {
            throw new ValidationException("minimum price must not be greater than maximum price");
        }
        if (minRating != null && (minRating < Rating.MIN_VALUE || minRating > Rating.MAX_VALUE)) {
            throw new ValidationException("minimum rating must be between "
                    + Rating.MIN_VALUE + " and " + Rating.MAX_VALUE);
        }
    }

    /** Fluent builder of {@link ProductFilter}. */
    public static final class Builder {

        private String categoryId;
        private Money minPrice;
        private Money maxPrice;
        private String brand;
        private Double minRating;
        private boolean inStockOnly;

        private Builder() {
        }

        public Builder categoryId(String id) {
            this.categoryId = id;
            return this;
        }

        public Builder minPrice(Money price) {
            this.minPrice = price;
            return this;
        }

        public Builder maxPrice(Money price) {
            this.maxPrice = price;
            return this;
        }

        public Builder brand(String brand) {
            this.brand = brand == null || brand.isBlank() ? null : brand.trim();
            return this;
        }

        public Builder minRating(Double rating) {
            this.minRating = rating;
            return this;
        }

        public Builder inStockOnly(boolean flag) {
            this.inStockOnly = flag;
            return this;
        }

        public ProductFilter build() {
            return new ProductFilter(this);
        }
    }
}
