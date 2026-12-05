package org.example;

import java.math.BigDecimal;
import java.util.List;

import org.example.model.Category;
import org.example.model.Email;
import org.example.model.User;
import org.example.model.UserRole;
import org.example.repository.UserRepository;
import org.example.service.CategoryService;
import org.example.service.PasswordEncoder;
import org.example.service.ProductManagementService;
import org.example.service.dto.ProductRequest;

/**
 * Fills the in-memory stores at start-up: a default manager, categories and sample products.
 */
public class SampleDataLoader {

    public static final String MANAGER_EMAIL = "manager@shop.com";
    public static final String MANAGER_PASSWORD = "Manager123";

    private final UserRepository userRepository;
    private final CategoryService categoryService;
    private final ProductManagementService productManagementService;
    private final PasswordEncoder passwordEncoder;

    public SampleDataLoader(UserRepository userRepository, CategoryService categoryService,
                            ProductManagementService productManagementService,
                            PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.categoryService = categoryService;
        this.productManagementService = productManagementService;
        this.passwordEncoder = passwordEncoder;
    }

    public void loadSampleData() {
        User manager = createDefaultManager();
        List<Category> categories = createSampleCategories();
        createSampleProducts(manager, categories);
    }

    private User createDefaultManager() {
        User manager = new User("Shop Manager", new Email(MANAGER_EMAIL), null,
                passwordEncoder.encode(MANAGER_PASSWORD), UserRole.MANAGER);
        userRepository.save(manager);
        return manager;
    }

    private List<Category> createSampleCategories() {
        return List.of(
                categoryService.createCategory("Electronics"),
                categoryService.createCategory("Books"),
                categoryService.createCategory("Clothing"),
                categoryService.createCategory("Home & Kitchen"));
    }

    private void createSampleProducts(User manager, List<Category> categories) {
        String electronics = categories.get(0).getId();
        String books = categories.get(1).getId();
        String clothing = categories.get(2).getId();
        String home = categories.get(3).getId();
        addProduct(manager, "Wireless Headphones", "Bluetooth over-ear headphones", "79.90", "Soundly", 25, electronics);
        addProduct(manager, "Smartphone X1", "6.5 inch display, 128 GB", "499.00", "Techno", 10, electronics);
        addProduct(manager, "USB-C Charger", "30 W fast charger", "19.99", "Techno", 100, electronics);
        addProduct(manager, "Clean Code", "A handbook of agile software craftsmanship", "34.50", "Prentice Hall", 40, books);
        addProduct(manager, "Design Patterns", "Elements of reusable object-oriented software", "42.00", "Addison-Wesley", 15, books);
        addProduct(manager, "Cotton T-Shirt", "100% cotton, unisex", "12.50", "Basics", 60, clothing);
        addProduct(manager, "Winter Jacket", "Warm waterproof jacket", "89.00", "NordWear", 8, clothing);
        addProduct(manager, "Coffee Maker", "Filter coffee machine, 1.2 L", "54.90", "BrewMate", 12, home);
    }

    private void addProduct(User manager, String name, String description, String price,
                            String brand, int stock, String categoryId) {
        productManagementService.createProduct(manager.getId(), new ProductRequest(name, description,
                new BigDecimal(price), brand, List.of(), categoryId), stock);
    }
}
