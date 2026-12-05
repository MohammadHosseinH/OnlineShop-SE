package org.example.cli.menu;

import org.example.cli.ApplicationLifecycle;
import org.example.cli.AuthCli;
import org.example.cli.CatalogCli;
import org.example.cli.SessionContext;

/**
 * Main menu for visitors who are not logged in.
 */
public class GuestMenu implements RoleMenu {

    private final Menu menu;

    public GuestMenu(AuthCli authCli, CatalogCli catalogCli, ApplicationLifecycle lifecycle) {
        this.menu = Menu.titled("Main menu (guest)")
                .row(new MenuOption("1", "Register", authCli::register),
                        new MenuOption("2", "Login", authCli::login),
                        new MenuOption("3", "Forgot password", authCli::recoverPassword))
                .row(new MenuOption("4", "Browse products", catalogCli::browseProducts),
                        new MenuOption("5", "Search", catalogCli::searchProducts),
                        new MenuOption("6", "Filter & sort", catalogCli::filterAndSortProducts),
                        new MenuOption("7", "Categories", catalogCli::browseCategories))
                .row(new MenuOption("0", "Exit", lifecycle::stop))
                .build();
    }

    @Override
    public boolean appliesTo(SessionContext sessionContext) {
        return !sessionContext.isLoggedIn();
    }

    @Override
    public Menu getMenu() {
        return menu;
    }
}
