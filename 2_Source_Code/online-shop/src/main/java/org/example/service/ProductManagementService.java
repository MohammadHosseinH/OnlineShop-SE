package org.example.service;

import java.util.List;

import org.example.model.Category;
import org.example.model.Money;
import org.example.model.Product;
import org.example.model.ProductDetails;
import org.example.repository.ProductRepository;
import org.example.service.dto.ProductRequest;

/**
 * Manager use cases that create, edit and deactivate products.
 */
public class ProductManagementService {

    private final ProductRepository productRepository;
    private final CategoryService categoryService;
    private final AccessGuard accessGuard;

    public ProductManagementService(ProductRepository productRepository, CategoryService categoryService,
                                    AccessGuard accessGuard) {
        this.productRepository = productRepository;
        this.categoryService = categoryService;
        this.accessGuard = accessGuard;
    }

    public Product createProduct(String managerId, ProductRequest request, int initialStock) {
        accessGuard.requireManager(managerId);
        Category category = categoryService.getActiveCategory(request.categoryId());
        Product product = new Product(toDetails(request), category, initialStock);
        productRepository.save(product);
        return product;
    }

    /** Updates descriptive data and category; stock is changed through the StockService. */
    public Product updateProduct(String managerId, String productId, ProductRequest request) {
        accessGuard.requireManager(managerId);
        Product product = productRepository.getById(productId);
        product.updateDetails(toDetails(request));
        product.changeCategory(categoryService.getActiveCategory(request.categoryId()));
        return product;
    }

    public void deactivateProduct(String managerId, String productId) {
        accessGuard.requireManager(managerId);
        productRepository.getById(productId).deactivate();
    }

    /** Every product, including inactive ones. */
    public List<Product> getAllProducts(String managerId) {
        accessGuard.requireManager(managerId);
        return productRepository.findAll();
    }

    private ProductDetails toDetails(ProductRequest request) {
        return new ProductDetails(request.name(), request.description(),
                new Money(request.price()), request.brand(), request.imageUrls());
    }
}
