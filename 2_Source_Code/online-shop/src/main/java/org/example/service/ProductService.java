package org.example.service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.example.model.Category;
import org.example.model.Money;
import org.example.model.Product;
import org.example.model.ProductDetails;
import org.example.model.ProductFilter;
import org.example.model.SearchPhrase;
import org.example.model.SortOption;
import org.example.model.exception.ResourceNotFoundException;
import org.example.service.dto.ProductRequest;

/**
 * Owns the in-memory product store: catalog browsing for everyone, product management for managers.
 */
public class ProductService {

    private final Map<String, Product> products = new LinkedHashMap<>();
    private final CategoryService categoryService;
    private final UserService userService;

    public ProductService(CategoryService categoryService, UserService userService) {
        this.categoryService = categoryService;
        this.userService = userService;
    }

    public Product createProduct(String managerId, ProductRequest request) {
        userService.requireManager(managerId);
        Category category = categoryService.getActiveCategory(request.categoryId());
        Product product = new Product(toDetails(request), category, request.stockQuantity());
        products.put(product.getId(), product);
        return product;
    }

    /** Updates descriptive data and category; stock is changed through the StockService. */
    public Product updateProduct(String managerId, String productId, ProductRequest request) {
        userService.requireManager(managerId);
        Product product = getById(productId);
        product.updateDetails(toDetails(request));
        product.changeCategory(categoryService.getActiveCategory(request.categoryId()));
        return product;
    }

    public void deactivateProduct(String managerId, String productId) {
        userService.requireManager(managerId);
        getById(productId).deactivate();
    }

    public List<Product> getAllProducts(String managerId) {
        userService.requireManager(managerId);
        return List.copyOf(products.values());
    }

    public List<Product> getActiveProducts() {
        return products.values().stream().filter(Product::isActive).toList();
    }

    /** Details of a product that customers are allowed to see. */
    public Product getProductDetails(String productId) {
        Product product = getById(productId);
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

    public Product getById(String productId) {
        Product product = products.get(productId);
        if (product == null) {
            throw new ResourceNotFoundException("Product not found");
        }
        return product;
    }

    private ProductDetails toDetails(ProductRequest request) {
        return new ProductDetails(request.name(), request.description(),
                new Money(request.price()), request.brand(), request.imageUrls());
    }
}
