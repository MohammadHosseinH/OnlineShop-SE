package org.example.repository.inmemory;

import org.example.model.Category;
import org.example.repository.CategoryRepository;

/**
 * In-memory {@link CategoryRepository}; data lives as long as the application runs.
 */
public class InMemoryCategoryRepository extends InMemoryRepository<Category> implements CategoryRepository {

    public InMemoryCategoryRepository() {
        super(Category::getId);
    }
}
