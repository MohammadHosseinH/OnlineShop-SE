package org.example.service;

import java.util.List;

import org.example.model.Product;
import org.example.model.ProductFilter;
import org.example.model.SearchPhrase;
import org.example.model.SortOption;
import org.example.model.exception.ResourceNotFoundException;
import org.example.repository.ProductRepository;

/**
 * Read-only catalog use cases that everyone (also guests) may use:
 * browsing, product details, search, filter and sort.
 */
public class CatalogService {

    private final ProductRepository productRepository;
    private final CategoryService categoryService;

    public CatalogService(ProductRepository productRepository, CategoryService categoryService) {
        this.productRepository = productRepository;
        this.categoryService = categoryService;
    }

    public List<Product> getActiveProducts() {
        return productRepository.findAll().stream().filter(Product::isActive).toList();
    }

    /** Details of a product that customers are allowed to see. */
    public Product getProductDetails(String productId) {
        Product product = productRepository.getById(productId);
        if (!product.isActive()) {
            throw new ResourceNotFoundException("Product not found");
        }
        return product;
    }

    public List<Product> searchProducts(String phrase) {
        String keyword = new SearchPhrase(phrase).getNormalizedValue();
        return getActiveProducts().stream().filter(product -> product.matchesKeyword(keyword)).toList();
    }

    public List<Product> filterAndSort(ProductFilter filter, SortOption sortOption) {
        if (filter.getCategoryId() != null) {
            categoryService.getActiveCategory(filter.getCategoryId());
        }
        List<Product> matching = getActiveProducts().stream().filter(filter::matches).toList();
        return sortOption == null
                ? matching
                : matching.stream().sorted(sortOption.getComparator()).toList();
    }

    public List<Product> getProductsByCategory(String categoryId) {
        categoryService.getActiveCategory(categoryId);
        return getActiveProducts().stream()
                .filter(product -> product.getCategory().getId().equals(categoryId))
                .toList();
    }
}
