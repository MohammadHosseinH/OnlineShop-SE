package org.example.model.filter;

import org.example.model.Product;
import org.example.model.Validations;

/**
 * Accepts products of one brand (case-insensitive).
 */
public final class BrandCriterion implements ProductCriterion {

    private final String brand;

    public BrandCriterion(String brand) {
        this.brand = Validations.requireNotBlank(brand, "brand");
    }

    @Override
    public boolean isSatisfiedBy(Product product) {
        return brand.equalsIgnoreCase(product.getBrand());
    }
}
