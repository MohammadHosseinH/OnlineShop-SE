package org.example.cli;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.example.model.Category;
import org.example.model.Money;
import org.example.model.Product;
import org.example.model.ProductFilter;
import org.example.model.Review;
import org.example.model.SortOption;
import org.example.service.CatalogService;
import org.example.service.CategoryService;
import org.example.service.ReviewService;

/**
 * Terminal screens for browsing, searching, filtering and categories (open to guests).
 */
public class CatalogCli {

    private final ConsoleIO io;
    private final CatalogService catalogService;
    private final CategoryService categoryService;
    private final ReviewService reviewService;
    private final ConsoleFormatter formatter;

    public CatalogCli(ConsoleIO io, CatalogService catalogService, CategoryService categoryService,
                      ReviewService reviewService, ConsoleFormatter formatter) {
        this.io = io;
        this.catalogService = catalogService;
        this.categoryService = categoryService;
        this.reviewService = reviewService;
        this.formatter = formatter;
    }

    public void browseProducts() {
        io.printHeader("Products");
        listAndInspect(catalogService.getActiveProducts());
    }

    public void showProductDetails(String productId) {
        Product product = catalogService.getProductDetails(productId);
        io.printHeader(product.getName());
        io.printLine(formatter.formatProductDetails(product));
        List<Review> reviews = reviewService.getReviews(productId);
        io.printLine("Reviews (" + reviews.size() + "):");
        reviews.forEach(review -> io.printLine("  " + formatter.formatReview(review)));
    }

    public void searchProducts() {
        io.printHeader("Search products");
        String phrase = io.readLine("Search phrase (max 100 characters)");
        List<Product> results = catalogService.searchProducts(phrase);
        io.printLine(results.size() + " product(s) found.");
        listAndInspect(results);
    }

    public void filterAndSortProducts() {
        io.printHeader("Filter and sort products");
        ProductFilter filter = readFilter();
        SortOption sortOption = readSortOption();
        List<Product> results = catalogService.filterAndSort(filter, sortOption);
        io.printLine(results.size() + " product(s) match.");
        listAndInspect(results);
    }

    public void browseCategories() {
        io.printHeader("Categories");
        Optional<Category> category = io.chooseFrom("Choose a category",
                categoryService.getActiveCategories(), Category::getName);
        if (category.isPresent()) {
            listAndInspect(catalogService.getProductsByCategory(category.get().getId()));
        }
    }

    private void listAndInspect(List<Product> products) {
        Optional<Product> chosen = io.chooseFrom("Choose a product to see its details",
                products, formatter::formatProductRow);
        if (chosen.isPresent()) {
            showProductDetails(chosen.get().getId());
        }
    }

    private ProductFilter readFilter() {
        Optional<Category> category = io.chooseFrom("Category filter (0 = any)",
                categoryService.getActiveCategories(), Category::getName);
        BigDecimal minPrice = io.readOptionalDecimal("Minimum price");
        BigDecimal maxPrice = io.readOptionalDecimal("Maximum price");
        String brand = io.readLine("Brand (Enter to skip)");
        BigDecimal minRating = io.readOptionalDecimal("Minimum rating (1-5)");
        boolean inStockOnly = io.readYesNo("Only products in stock?");
        return ProductFilter.builder()
                .categoryId(category.map(Category::getId).orElse(null))
                .minPrice(minPrice == null ? null : new Money(minPrice))
                .maxPrice(maxPrice == null ? null : new Money(maxPrice))
                .brand(brand)
                .minRating(minRating == null ? null : minRating.doubleValue())
                .inStockOnly(inStockOnly)
                .build();
    }

    private SortOption readSortOption() {
        Optional<SortOption> option = io.chooseFrom("Sort by (0 = no sorting)",
                Arrays.asList(SortOption.values()), SortOption::getDisplayName);
        return option.orElse(null);
    }
}
