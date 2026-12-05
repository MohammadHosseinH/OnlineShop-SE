package org.example.cli;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.example.model.Category;
import org.example.model.Product;
import org.example.model.exception.ValidationException;
import org.example.service.CategoryService;
import org.example.service.ProductManagementService;
import org.example.service.dto.ProductRequest;

/**
 * Manager screens to create, edit and deactivate products.
 */
public class ProductManagementCli {

    private final ConsoleIO io;
    private final ProductManagementService productManagementService;
    private final CategoryService categoryService;
    private final ProductFormatter formatter;
    private final SessionContext sessionContext;

    public ProductManagementCli(ConsoleIO io, ProductManagementService productManagementService,
                                CategoryService categoryService,
                                ProductFormatter formatter, SessionContext sessionContext) {
        this.io = io;
        this.productManagementService = productManagementService;
        this.categoryService = categoryService;
        this.formatter = formatter;
        this.sessionContext = sessionContext;
    }

    public void createProduct() {
        io.printHeader("Create product");
        ProductForm form = readProductForm(true);
        Product product = productManagementService.createProduct(sessionContext.getCurrentUserId(),
                form.request(), form.initialStock());
        io.printSuccess("Product '" + product.getName() + "' created.");
    }

    public void editProduct() {
        io.printHeader("Edit product");
        Optional<Product> chosen = chooseProduct("Which product do you want to edit?", false);
        if (chosen.isPresent()) {
            Product product = chosen.get();
            io.printLine("Stock is changed under 'Change stock'; it stays " + product.getStockQuantity() + ".");
            productManagementService.updateProduct(sessionContext.getCurrentUserId(), product.getId(),
                    readProductForm(false).request());
            io.printSuccess("Product updated.");
        }
    }

    public void deactivateProduct() {
        io.printHeader("Deactivate product");
        Optional<Product> chosen = chooseProduct("Which product do you want to deactivate?", true);
        if (chosen.isPresent() && io.readYesNo("Hide '" + chosen.get().getName() + "' from customers?")) {
            productManagementService.deactivateProduct(sessionContext.getCurrentUserId(), chosen.get().getId());
            io.printSuccess("Product deactivated. Existing orders are not affected.");
        }
    }

    private Optional<Product> chooseProduct(String title, boolean activeOnly) {
        List<Product> products = productManagementService.getAllProducts(sessionContext.getCurrentUserId()).stream()
                .filter(product -> !activeOnly || product.isActive())
                .toList();
        return io.chooseFrom(title, products, formatter::formatProductRow);
    }

    /** Reads product data; the initial stock is asked only when creating a product. */
    private ProductForm readProductForm(boolean askInitialStock) {
        String name = io.readLine("Name");
        String description = io.readLine("Description");
        BigDecimal price = io.readDecimal("Price");
        String brand = io.readLine("Brand");
        String images = io.readLine("Image URLs, comma separated (optional)");
        int initialStock = askInitialStock ? io.readInt("Initial stock") : 0;
        Category category = io.chooseFrom("Category", categoryService.getActiveCategories(), Category::getName)
                .orElseThrow(() -> new ValidationException("a category is required"));
        return new ProductForm(new ProductRequest(name, description, price, brand, parseImageUrls(images),
                category.getId()), initialStock);
    }

    private List<String> parseImageUrls(String raw) {
        return raw.isBlank() ? List.of() : Arrays.stream(raw.split(",")).map(String::trim).toList();
    }

    /** Input of the product form: the shared product data plus the stock used only on creation. */
    private record ProductForm(ProductRequest request, int initialStock) {
    }
}
