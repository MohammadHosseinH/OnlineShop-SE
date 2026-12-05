package org.example.model.filter;

import org.example.model.Product;
import org.example.model.Validations;

/**
 * Accepts products of one category.
 */
public final class CategoryCriterion implements ProductCriterion {

    private final String categoryId;

    public CategoryCriterion(String categoryId) {
        this.categoryId = Validations.requireNonNull(categoryId, "category id");
    }

    @Override
    public boolean isSatisfiedBy(Product product) {
        return categoryId.equals(product.getCategory().getId());
    }
}
