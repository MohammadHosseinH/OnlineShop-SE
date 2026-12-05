package org.example;

import java.util.List;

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
import org.example.repository.CartRepository;
import org.example.repository.CategoryRepository;
import org.example.repository.OrderRepository;
import org.example.repository.ProductRepository;
import org.example.repository.UserRepository;
import org.example.repository.inmemory.InMemoryCartRepository;
import org.example.repository.inmemory.InMemoryCategoryRepository;
import org.example.repository.inmemory.InMemoryLoginSessionRepository;
import org.example.repository.inmemory.InMemoryOrderRepository;
import org.example.repository.inmemory.InMemoryPasswordResetTokenRepository;
import org.example.repository.inmemory.InMemoryPaymentRepository;
import org.example.repository.inmemory.InMemoryProductRepository;
import org.example.repository.inmemory.InMemoryStockChangeLogRepository;
import org.example.repository.inmemory.InMemoryUserRepository;
import org.example.service.AccessGuard;
import org.example.service.AddressService;
import org.example.service.AuthService;
import org.example.service.CartService;
import org.example.service.CatalogService;
import org.example.service.CategoryService;
import org.example.service.CheckoutService;
import org.example.service.ContactDetailsValidator;
import org.example.service.MinimumLengthPasswordPolicy;
import org.example.service.OrderManagementService;
import org.example.service.OrderService;
import org.example.service.PasswordEncoder;
import org.example.service.PasswordPolicy;
import org.example.service.PasswordRecoveryService;
import org.example.service.PaymentGateway;
import org.example.service.PaymentService;
import org.example.service.ProductManagementService;
import org.example.service.ProfileService;
import org.example.service.RegistrationService;
import org.example.service.ReviewService;
import org.example.service.RoleBasedAccessGuard;
import org.example.service.Sha256PasswordEncoder;
import org.example.service.SimulatedPaymentGateway;
import org.example.service.StockService;

/**
 * Entry point: wires every layer together (manual dependency injection) and starts the CLI.
 */
public final class Main {

    private static final int MIN_PASSWORD_LENGTH = 8;

    private Main() {
    }

    public static void main(String[] args) {
        buildApplication().run();
    }

    private static CliApplication buildApplication() {
        PasswordEncoder passwordEncoder = new Sha256PasswordEncoder();
        PaymentGateway paymentGateway = new SimulatedPaymentGateway();
        PasswordPolicy passwordPolicy = new MinimumLengthPasswordPolicy(MIN_PASSWORD_LENGTH);

        UserRepository userRepository = new InMemoryUserRepository();
        CategoryRepository categoryRepository = new InMemoryCategoryRepository();
        ProductRepository productRepository = new InMemoryProductRepository();
        CartRepository cartRepository = new InMemoryCartRepository();
        OrderRepository orderRepository = new InMemoryOrderRepository();

        AccessGuard accessGuard = new RoleBasedAccessGuard(userRepository);
        ContactDetailsValidator contactValidator = new ContactDetailsValidator(userRepository);
        RegistrationService registrationService = new RegistrationService(userRepository, contactValidator,
                passwordPolicy, passwordEncoder);
        AuthService authService = new AuthService(userRepository, passwordEncoder,
                new InMemoryLoginSessionRepository());
        PasswordRecoveryService passwordRecoveryService = new PasswordRecoveryService(userRepository,
                new InMemoryPasswordResetTokenRepository(), passwordPolicy, passwordEncoder);
        ProfileService profileService = new ProfileService(userRepository, contactValidator);
        AddressService addressService = new AddressService(accessGuard);
        CategoryService categoryService = new CategoryService(categoryRepository);
        CatalogService catalogService = new CatalogService(productRepository, categoryService);
        ProductManagementService productManagementService = new ProductManagementService(productRepository,
                categoryService, accessGuard);
        StockService stockService = new StockService(new InMemoryStockChangeLogRepository(),
                productRepository, accessGuard);
        CartService cartService = new CartService(cartRepository, accessGuard, productRepository);
        CheckoutService checkoutService = new CheckoutService(orderRepository, accessGuard, cartService,
                addressService);
        OrderService orderService = new OrderService(orderRepository, accessGuard);
        OrderManagementService orderManagementService = new OrderManagementService(orderRepository,
                accessGuard);
        PaymentService paymentService = new PaymentService(new InMemoryPaymentRepository(), orderService,
                stockService, paymentGateway, List.of(stockService));
        ReviewService reviewService = new ReviewService(productRepository, orderService, accessGuard);

        new SampleDataLoader(userRepository, categoryService, productManagementService, passwordEncoder)
                .loadSampleData();

        ConsoleIO io = new ConsoleIO(System.in, System.out);
        ConsoleFormatter formatter = new ConsoleFormatter();
        SessionContext sessionContext = new SessionContext();

        AuthCli authCli = new AuthCli(io, registrationService, authService, passwordRecoveryService,
                sessionContext);
        ProfileCli profileCli = new ProfileCli(io, profileService, addressService, formatter, sessionContext);
        CatalogCli catalogCli = new CatalogCli(io, catalogService, categoryService, reviewService, formatter);
        CartCli cartCli = new CartCli(io, cartService, catalogService, formatter, sessionContext);
        CheckoutCli checkoutCli = new CheckoutCli(io, checkoutService, paymentService, addressService,
                formatter, sessionContext);
        OrderCli orderCli = new OrderCli(io, orderService, checkoutCli, formatter, sessionContext);
        ReviewCli reviewCli = new ReviewCli(io, reviewService, formatter, sessionContext);
        ProductManagementCli productManagementCli = new ProductManagementCli(io, productManagementService,
                categoryService, formatter, sessionContext);
        StockManagementCli stockManagementCli = new StockManagementCli(io, stockService,
                productManagementService, formatter, sessionContext);
        OrderManagementCli orderManagementCli = new OrderManagementCli(io, orderManagementService, formatter,
                sessionContext);

        io.printLine("Demo manager account -> " + SampleDataLoader.MANAGER_EMAIL
                + " / " + SampleDataLoader.MANAGER_PASSWORD);
        return new CliApplication(io, sessionContext, authCli, profileCli, catalogCli, cartCli,
                checkoutCli, orderCli, reviewCli, productManagementCli, stockManagementCli,
                orderManagementCli);
    }
}
