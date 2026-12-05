package org.example.cli;

import java.util.List;

import org.example.cli.menu.Menu;
import org.example.cli.menu.RoleMenu;
import org.example.model.exception.DomainException;

/**
 * Main loop of the terminal application. Contains no business rules and no menu entries:
 * it shows the menu that fits the current user, runs the chosen option and prints domain errors.
 * New menus or options are added without changing this class (OCP).
 */
public class CliApplication {

    private final ConsoleIO io;
    private final SessionContext sessionContext;
    private final List<RoleMenu> roleMenus;
    private final ApplicationLifecycle lifecycle;

    public CliApplication(ConsoleIO io, SessionContext sessionContext, List<RoleMenu> roleMenus,
                          ApplicationLifecycle lifecycle) {
        this.io = io;
        this.sessionContext = sessionContext;
        this.roleMenus = List.copyOf(roleMenus);
        this.lifecycle = lifecycle;
    }

    public void run() {
        io.printLine("Welcome to the Online Shop!");
        while (lifecycle.isRunning()) {
            try {
                showMenuForCurrentUser();
            } catch (DomainException e) {
                io.printError(e.getMessage());
            } catch (IllegalStateException inputClosed) {
                lifecycle.stop();
            }
        }
        io.printLine("Goodbye!");
    }

    private void showMenuForCurrentUser() {
        Menu menu = currentMenu();
        io.printHeader(menu.getTitle());
        menu.getLines().forEach(io::printLine);
        String choice = io.readLine("Choose");
        menu.findOption(choice).ifPresentOrElse(
                option -> option.action().run(),
                () -> io.printError("Unknown option"));
    }

    private Menu currentMenu() {
        return roleMenus.stream()
                .filter(roleMenu -> roleMenu.appliesTo(sessionContext))
                .findFirst()
                .map(RoleMenu::getMenu)
                .orElseThrow(() -> new IllegalStateException("No menu for the current user"));
    }
}
