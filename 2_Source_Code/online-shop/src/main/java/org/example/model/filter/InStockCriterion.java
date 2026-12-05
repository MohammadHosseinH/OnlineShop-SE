package org.example.model.filter;

import org.example.model.Product;

/**
 * Accepts products that have at least one unit in stock.
 */
public final class InStockCriterion implements ProductCriterion {

    @Override
    public boolean isSatisfiedBy(Product product) {
        return product.hasEnoughStock(1);
    }
}
