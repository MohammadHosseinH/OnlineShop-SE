package org.example.cli;

import org.example.model.exception.DomainException;

/**
 * Main menu loop of the terminal application. Contains no business rules: it only
 * routes menu choices to the feature screens and prints domain errors.
 */
public class CliApplication {

    private final ConsoleIO io;
    private final SessionContext sessionContext;
    private final AuthCli authCli;
    private final ProfileCli profileCli;
    private final CatalogCli catalogCli;
    private final CartCli cartCli;
    private final CheckoutCli checkoutCli;
    private final OrderCli orderCli;
    private final ReviewCli reviewCli;
    private final ProductManagementCli productManagementCli;
    private final StockManagementCli stockManagementCli;
    private final OrderManagementCli orderManagementCli;

    private boolean running = true;

    public CliApplication(ConsoleIO io, SessionContext sessionContext, AuthCli authCli,
                          ProfileCli profileCli, CatalogCli catalogCli, CartCli cartCli,
                          CheckoutCli checkoutCli, OrderCli orderCli, ReviewCli reviewCli,
                          ProductManagementCli productManagementCli,
                          StockManagementCli stockManagementCli,
                          OrderManagementCli orderManagementCli) {
        this.io = io;
        this.sessionContext = sessionContext;
        this.authCli = authCli;
        this.profileCli = profileCli;
        this.catalogCli = catalogCli;
        this.cartCli = cartCli;
        this.checkoutCli = checkoutCli;
        this.orderCli = orderCli;
        this.reviewCli = reviewCli;
        this.productManagementCli = productManagementCli;
        this.stockManagementCli = stockManagementCli;
        this.orderManagementCli = orderManagementCli;
    }

    public void run() {
        io.printLine("Welcome to the Online Shop!");
        while (running) {
            try {
                showMenuForCurrentUser();
            } catch (DomainException e) {
                io.printError(e.getMessage());
            } catch (IllegalStateException inputClosed) {
                running = false;
            }
        }
        io.printLine("Goodbye!");
    }

    private void showMenuForCurrentUser() {
        if (!sessionContext.isLoggedIn()) {
            showGuestMenu();
        } else if (sessionContext.isManager()) {
            showManagerMenu();
        } else {
            showCustomerMenu();
        }
    }

    private void showGuestMenu() {
        io.printHeader("Main menu (guest)");
        io.printLine("1. Register   2. Login   3. Forgot password");
        io.printLine("4. Browse products   5. Search   6. Filter & sort   7. Categories");
        io.printLine("0. Exit");
        switch (io.readLine("Choose")) {
            case "1" -> authCli.register();
            case "2" -> authCli.login();
            case "3" -> authCli.recoverPassword();
            case "4" -> catalogCli.browseProducts();
            case "5" -> catalogCli.searchProducts();
            case "6" -> catalogCli.filterAndSortProducts();
            case "7" -> catalogCli.browseCategories();
            case "0" -> running = false;
            default -> io.printError("Unknown option");
        }
    }

    private void showCustomerMenu() {
        io.printHeader("Main menu (customer)");
        io.printLine("1. Browse products   2. Search   3. Filter & sort   4. Categories");
        io.printLine("5. Add to cart   6. View cart   7. Edit cart   8. Checkout");
        io.printLine("9. My orders   10. Order details / pay   11. Write a review");
        io.printLine("12. My profile   13. Edit profile   14. My addresses");
        io.printLine("0. Logout");
        switch (io.readLine("Choose")) {
            case "1" -> catalogCli.browseProducts();
            case "2" -> catalogCli.searchProducts();
            case "3" -> catalogCli.filterAndSortProducts();
            case "4" -> catalogCli.browseCategories();
            case "5" -> cartCli.addToCart();
            case "6" -> cartCli.showCart();
            case "7" -> cartCli.editCart();
            case "8" -> checkoutCli.startCheckout();
            case "9" -> orderCli.showOrderHistory();
            case "10" -> orderCli.showOrderDetails();
            case "11" -> reviewCli.writeReview();
            case "12" -> profileCli.showProfile();
            case "13" -> profileCli.editProfile();
            case "14" -> profileCli.showAddressMenu();
            case "0" -> authCli.logout();
            default -> io.printError("Unknown option");
        }
    }

    private void showManagerMenu() {
        io.printHeader("Main menu (manager)");
        io.printLine("1. Create product   2. Edit product   3. Deactivate product");
        io.printLine("4. View stock   5. Change stock   6. Stock history");
        io.printLine("7. All orders   8. Orders by status   9. Order details");
        io.printLine("10. Browse products");
        io.printLine("0. Logout");
        switch (io.readLine("Choose")) {
            case "1" -> productManagementCli.createProduct();
            case "2" -> productManagementCli.editProduct();
            case "3" -> productManagementCli.deactivateProduct();
            case "4" -> stockManagementCli.showStock();
            case "5" -> stockManagementCli.changeStock();
            case "6" -> stockManagementCli.showStockHistory();
            case "7" -> orderManagementCli.showAllOrders();
            case "8" -> orderManagementCli.filterOrdersByStatus();
            case "9" -> orderManagementCli.showOrderDetails();
            case "10" -> catalogCli.browseProducts();
            case "0" -> authCli.logout();
            default -> io.printError("Unknown option");
        }
    }
}
