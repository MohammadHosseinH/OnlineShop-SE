package org.example.service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.example.model.Category;
import org.example.model.exception.BusinessRuleException;
import org.example.model.exception.ResourceNotFoundException;

/**
 * Owns the in-memory category store.
 */
public class CategoryService {

    private final Map<String, Category> categories = new LinkedHashMap<>();

    public Category createCategory(String name) {
        Category category = new Category(name);
        boolean duplicate = categories.values().stream()
                .anyMatch(existing -> existing.getName().equalsIgnoreCase(category.getName()));
        if (duplicate) {
            throw new BusinessRuleException("A category with this name already exists");
        }
        categories.put(category.getId(), category);
        return category;
    }

    public List<Category> getActiveCategories() {
        return categories.values().stream().filter(Category::isActive).toList();
    }

    /** Returns the category only if it exists and is active. */
    public Category getActiveCategory(String categoryId) {
        Category category = getById(categoryId);
        if (!category.isActive()) {
            throw new ResourceNotFoundException("Category not found");
        }
        return category;
    }

    public Category getById(String categoryId) {
        Category category = categories.get(categoryId);
        if (category == null) {
            throw new ResourceNotFoundException("Category not found");
        }
        return category;
    }
}
