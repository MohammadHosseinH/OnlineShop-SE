package org.example.service;

import java.util.List;

import org.example.model.Category;
import org.example.model.exception.BusinessRuleException;
import org.example.model.exception.ResourceNotFoundException;
import org.example.repository.CategoryRepository;

/**
 * Category use cases. Categories are stored through the {@link CategoryRepository} abstraction.
 */
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    public Category createCategory(String name) {
        Category category = new Category(name);
        boolean duplicate = categoryRepository.findAll().stream()
                .anyMatch(existing -> existing.getName().equalsIgnoreCase(category.getName()));
        if (duplicate) {
            throw new BusinessRuleException("A category with this name already exists");
        }
        categoryRepository.save(category);
        return category;
    }

    public List<Category> getActiveCategories() {
        return categoryRepository.findAll().stream().filter(Category::isActive).toList();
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
        return categoryRepository.getById(categoryId);
    }
}
