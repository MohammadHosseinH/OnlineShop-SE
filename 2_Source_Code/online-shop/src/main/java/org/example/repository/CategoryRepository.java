package org.example.repository;

import org.example.model.Category;
import org.example.model.exception.ResourceNotFoundException;

/**
 * Storage abstraction for {@link Category} entities.
 */
public interface CategoryRepository extends Repository<Category> {

    /** Returns the category or fails with {@link ResourceNotFoundException}. */
    default Category getById(String categoryId) {
        return findById(categoryId).orElseThrow(() -> new ResourceNotFoundException("Category not found"));
    }
}
