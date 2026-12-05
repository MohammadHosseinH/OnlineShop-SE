package org.example.repository.inmemory;

import org.example.model.Product;
import org.example.repository.ProductRepository;

/**
 * In-memory {@link ProductRepository}; data lives as long as the application runs.
 */
public class InMemoryProductRepository extends InMemoryRepository<Product> implements ProductRepository {

    public InMemoryProductRepository() {
        super(Product::getId);
    }
}
