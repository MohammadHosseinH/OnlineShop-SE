package org.example.cli.menu;

import org.example.cli.AuthCli;
import org.example.cli.CartCli;
import org.example.cli.CatalogCli;
import org.example.cli.CheckoutCli;
import org.example.cli.OrderCli;
import org.example.cli.ProfileCli;
import org.example.cli.ReviewCli;
import org.example.cli.SessionContext;

/**
 * Main menu for logged-in customers.
 */
public class CustomerMenu implements RoleMenu {

    private final Menu menu;

    public CustomerMenu(AuthCli authCli, CatalogCli catalogCli, CartCli cartCli, CheckoutCli checkoutCli,
                        OrderCli orderCli, ReviewCli reviewCli, ProfileCli profileCli) {
        this.menu = Menu.titled("Main menu (customer)")
                .row(new MenuOption("1", "Browse products", catalogCli::browseProducts),
                        new MenuOption("2", "Search", catalogCli::searchProducts),
                        new MenuOption("3", "Filter & sort", catalogCli::filterAndSortProducts),
                        new MenuOption("4", "Categories", catalogCli::browseCategories))
                .row(new MenuOption("5", "Add to cart", cartCli::addToCart),
                        new MenuOption("6", "View cart", cartCli::showCart),
                        new MenuOption("7", "Edit cart", cartCli::editCart),
                        new MenuOption("8", "Checkout", checkoutCli::startCheckout))
                .row(new MenuOption("9", "My orders", orderCli::showOrderHistory),
                        new MenuOption("10", "Order details / pay", orderCli::showOrderDetails),
                        new MenuOption("11", "Write a review", reviewCli::writeReview))
                .row(new MenuOption("12", "My profile", profileCli::showProfile),
                        new MenuOption("13", "Edit profile", profileCli::editProfile),
                        new MenuOption("14", "My addresses", profileCli::showAddressMenu))
                .row(new MenuOption("0", "Logout", authCli::logout))
                .build();
    }

    @Override
    public boolean appliesTo(SessionContext sessionContext) {
        return sessionContext.isLoggedIn() && !sessionContext.isManager();
    }

    @Override
    public Menu getMenu() {
        return menu;
    }
}
