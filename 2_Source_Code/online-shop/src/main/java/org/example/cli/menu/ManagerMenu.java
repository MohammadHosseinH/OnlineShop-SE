package org.example.cli.menu;

import org.example.cli.AuthCli;
import org.example.cli.CatalogCli;
import org.example.cli.OrderManagementCli;
import org.example.cli.ProductManagementCli;
import org.example.cli.SessionContext;
import org.example.cli.StockManagementCli;

/**
 * Main menu for logged-in shop managers.
 */
public class ManagerMenu implements RoleMenu {

    private final Menu menu;

    public ManagerMenu(AuthCli authCli, CatalogCli catalogCli, ProductManagementCli productManagementCli,
                       StockManagementCli stockManagementCli, OrderManagementCli orderManagementCli) {
        this.menu = Menu.titled("Main menu (manager)")
                .row(new MenuOption("1", "Create product", productManagementCli::createProduct),
                        new MenuOption("2", "Edit product", productManagementCli::editProduct),
                        new MenuOption("3", "Deactivate product", productManagementCli::deactivateProduct))
                .row(new MenuOption("4", "View stock", stockManagementCli::showStock),
                        new MenuOption("5", "Change stock", stockManagementCli::changeStock),
                        new MenuOption("6", "Stock history", stockManagementCli::showStockHistory))
                .row(new MenuOption("7", "All orders", orderManagementCli::showAllOrders),
                        new MenuOption("8", "Orders by status", orderManagementCli::filterOrdersByStatus),
                        new MenuOption("9", "Order details", orderManagementCli::showOrderDetails))
                .row(new MenuOption("10", "Browse products", catalogCli::browseProducts))
                .row(new MenuOption("0", "Logout", authCli::logout))
                .build();
    }

    @Override
    public boolean appliesTo(SessionContext sessionContext) {
        return sessionContext.isManager();
    }

    @Override
    public Menu getMenu() {
        return menu;
    }
}
