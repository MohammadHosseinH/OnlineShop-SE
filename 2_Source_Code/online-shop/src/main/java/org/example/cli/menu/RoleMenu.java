package org.example.cli.menu;

import org.example.cli.SessionContext;

/**
 * The main menu of one kind of user (guest, customer, manager...).
 * A new kind of user gets a new implementation; the application loop stays unchanged (OCP).
 */
public interface RoleMenu {

    /** True when this menu is the one to show for the current session. */
    boolean appliesTo(SessionContext sessionContext);

    Menu getMenu();
}
