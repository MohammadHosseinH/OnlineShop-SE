package org.example.repository;

import org.example.model.Product;
import org.example.model.exception.ResourceNotFoundException;

/**
 * Storage abstraction for {@link Product} entities.
 */
public interface ProductRepository extends Repository<Product> {

    /** Returns the product or fails with {@link ResourceNotFoundException}. */
    default Product getById(String productId) {
        return findById(productId).orElseThrow(() -> new ResourceNotFoundException("Product not found"));
    }
}
