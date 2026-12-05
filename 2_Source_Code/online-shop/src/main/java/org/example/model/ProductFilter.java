package org.example.model;

import java.util.ArrayList;
import java.util.List;

import org.example.model.filter.BrandCriterion;
import org.example.model.filter.CategoryCriterion;
import org.example.model.filter.InStockCriterion;
import org.example.model.filter.MinimumRatingCriterion;
import org.example.model.filter.PriceRangeCriterion;
import org.example.model.filter.ProductCriterion;

/**
 * Immutable set of optional product filters. Create it with {@link #builder()}.
 *
 * <p>The filter is a list of {@link ProductCriterion} objects that must all be satisfied.
 * It is closed for modification but open for extension: a new kind of filter is a new
 * criterion class, added through {@link Builder#criterion(ProductCriterion)} (OCP).
 */
public final class ProductFilter {

    private final String categoryId;
    private final List<ProductCriterion> criteria;

    private ProductFilter(String categoryId, List<ProductCriterion> criteria) {
        this.categoryId = categoryId;
        this.criteria = List.copyOf(criteria);
    }

    public static Builder builder() {
        return new Builder();
    }

    /** A filter that accepts every product. */
    public static ProductFilter none() {
        return builder().build();
    }

    public boolean matches(Product product) {
        return criteria.stream().allMatch(criterion -> criterion.isSatisfiedBy(product));
    }

    /** The category the filter is limited to, or {@code null} for any category. */
    public String getCategoryId() {
        return categoryId;
    }

    /** Fluent builder of {@link ProductFilter}. */
    public static final class Builder {

        private String categoryId;
        private Money minPrice;
        private Money maxPrice;
        private String brand;
        private Double minRating;
        private boolean inStockOnly;
        private final List<ProductCriterion> extraCriteria = new ArrayList<>();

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

        /** Adds any further condition without changing this class. */
        public Builder criterion(ProductCriterion criterion) {
            this.extraCriteria.add(Validations.requireNonNull(criterion, "criterion"));
            return this;
        }

        public ProductFilter build() {
            List<ProductCriterion> criteria = new ArrayList<>();
            if (categoryId != null) {
                criteria.add(new CategoryCriterion(categoryId));
            }
            if (minPrice != null || maxPrice != null) {
                criteria.add(new PriceRangeCriterion(minPrice, maxPrice));
            }
            if (brand != null) {
                criteria.add(new BrandCriterion(brand));
            }
            if (minRating != null) {
                criteria.add(new MinimumRatingCriterion(minRating));
            }
            if (inStockOnly) {
                criteria.add(new InStockCriterion());
            }
            criteria.addAll(extraCriteria);
            return new ProductFilter(categoryId, criteria);
        }
    }
}
