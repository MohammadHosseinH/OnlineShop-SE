package org.example;

import org.example.cli.AuthCli;
import org.example.cli.CartCli;
import org.example.cli.CatalogCli;
import org.example.cli.CheckoutCli;
import org.example.cli.CliApplication;
import org.example.cli.ConsoleFormatter;
import org.example.cli.ConsoleIO;
import org.example.cli.OrderCli;
import org.example.cli.OrderManagementCli;
import org.example.cli.ProductManagementCli;
import org.example.cli.ProfileCli;
import org.example.cli.ReviewCli;
import org.example.cli.SessionContext;
import org.example.cli.StockManagementCli;
import org.example.repository.inmemory.InMemoryCartRepository;
import org.example.repository.inmemory.InMemoryCategoryRepository;
import org.example.repository.inmemory.InMemoryLoginSessionRepository;
import org.example.repository.inmemory.InMemoryOrderRepository;
import org.example.repository.inmemory.InMemoryPasswordResetTokenRepository;
import org.example.repository.inmemory.InMemoryPaymentRepository;
import org.example.repository.inmemory.InMemoryProductRepository;
import org.example.repository.inmemory.InMemoryStockChangeLogRepository;
import org.example.repository.inmemory.InMemoryUserRepository;
import org.example.service.AddressService;
import org.example.service.AuthService;
import org.example.service.CartService;
import org.example.service.CategoryService;
import org.example.service.OrderService;
import org.example.service.PasswordEncoder;
import org.example.service.PaymentGateway;
import org.example.service.PaymentService;
import org.example.service.ProductService;
import org.example.service.ReviewService;
import org.example.service.Sha256PasswordEncoder;
import org.example.service.SimulatedPaymentGateway;
import org.example.service.StockService;
import org.example.service.UserService;

/**
 * Entry point: wires every layer together (manual dependency injection) and starts the CLI.
 */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        buildApplication().run();
    }

    private static CliApplication buildApplication() {
        PasswordEncoder passwordEncoder = new Sha256PasswordEncoder();
        PaymentGateway paymentGateway = new SimulatedPaymentGateway();

        UserService userService = new UserService(new InMemoryUserRepository());
        AuthService authService = new AuthService(userService, passwordEncoder,
                new InMemoryLoginSessionRepository(), new InMemoryPasswordResetTokenRepository());
        AddressService addressService = new AddressService(userService);
        CategoryService categoryService = new CategoryService(new InMemoryCategoryRepository());
        ProductService productService = new ProductService(new InMemoryProductRepository(),
                categoryService, userService);
        StockService stockService = new StockService(new InMemoryStockChangeLogRepository(),
                productService, userService);
        CartService cartService = new CartService(new InMemoryCartRepository(), userService, productService);
        OrderService orderService = new OrderService(new InMemoryOrderRepository(), userService,
                cartService, addressService);
        PaymentService paymentService = new PaymentService(new InMemoryPaymentRepository(), orderService,
                stockService, paymentGateway);
        ReviewService reviewService = new ReviewService(productService, orderService, userService);

        new SampleDataLoader(userService, categoryService, productService, passwordEncoder).loadSampleData();

        ConsoleIO io = new ConsoleIO(System.in, System.out);
        ConsoleFormatter formatter = new ConsoleFormatter();
        SessionContext sessionContext = new SessionContext();

        AuthCli authCli = new AuthCli(io, authService, sessionContext);
        ProfileCli profileCli = new ProfileCli(io, userService, addressService, formatter, sessionContext);
        CatalogCli catalogCli = new CatalogCli(io, productService, categoryService, reviewService, formatter);
        CartCli cartCli = new CartCli(io, cartService, productService, formatter, sessionContext);
        CheckoutCli checkoutCli = new CheckoutCli(io, orderService, paymentService, addressService,
                formatter, sessionContext);
        OrderCli orderCli = new OrderCli(io, orderService, checkoutCli, formatter, sessionContext);
        ReviewCli reviewCli = new ReviewCli(io, reviewService, formatter, sessionContext);
        ProductManagementCli productManagementCli = new ProductManagementCli(io, productService,
                categoryService, formatter, sessionContext);
        StockManagementCli stockManagementCli = new StockManagementCli(io, stockService, productService,
                formatter, sessionContext);
        OrderManagementCli orderManagementCli = new OrderManagementCli(io, orderService, formatter,
                sessionContext);

        io.printLine("Demo manager account -> " + SampleDataLoader.MANAGER_EMAIL
                + " / " + SampleDataLoader.MANAGER_PASSWORD);
        return new CliApplication(io, sessionContext, authCli, profileCli, catalogCli, cartCli,
                checkoutCli, orderCli, reviewCli, productManagementCli, stockManagementCli,
                orderManagementCli);
    }
}
