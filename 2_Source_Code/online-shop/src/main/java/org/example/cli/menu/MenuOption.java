package org.example.cli.menu;

/**
 * One choosable entry of a menu: the key the user types, its label and what it does.
 */
public record MenuOption(String key, String label, Runnable action) {

    /** How the option is shown in the menu, e.g. "1. Register". */
    public String display() {
        return key + ". " + label;
    }
}
