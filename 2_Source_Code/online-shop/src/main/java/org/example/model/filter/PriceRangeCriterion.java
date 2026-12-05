package org.example.model.filter;

import org.example.model.Money;
import org.example.model.Product;
import org.example.model.exception.ValidationException;

/**
 * Accepts products whose price lies within the bounds; a {@code null} bound is open.
 */
public final class PriceRangeCriterion implements ProductCriterion {

    private final Money minPrice;
    private final Money maxPrice;

    public PriceRangeCriterion(Money minPrice, Money maxPrice) {
        if (minPrice != null && maxPrice != null && minPrice.isGreaterThan(maxPrice)) {
            throw new ValidationException("minimum price must not be greater than maximum price");
        }
        this.minPrice = minPrice;
        this.maxPrice = maxPrice;
    }

    @Override
    public boolean isSatisfiedBy(Product product) {
        Money price = product.getPrice();
        boolean aboveMin = minPrice == null || !minPrice.isGreaterThan(price);
        boolean belowMax = maxPrice == null || !price.isGreaterThan(maxPrice);
        return aboveMin && belowMax;
    }
}
