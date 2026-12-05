package org.example.model.filter;

import org.example.model.Product;

/**
 * One condition a product must meet to pass a {@link org.example.model.ProductFilter}.
 * A new kind of filter is added as a new implementation; existing classes stay unchanged (OCP).
 */
@FunctionalInterface
public interface ProductCriterion {

    boolean isSatisfiedBy(Product product);
}
