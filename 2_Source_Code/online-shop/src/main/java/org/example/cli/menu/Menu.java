package org.example.cli.menu;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Immutable menu: a title and rows of options. Adding an option is a data change in the
 * code that builds the menu, not a change to the menu loop (OCP).
 */
public final class Menu {

    private static final String OPTION_SEPARATOR = "   ";

    private final String title;
    private final List<List<MenuOption>> rows;

    private Menu(String title, List<List<MenuOption>> rows) {
        this.title = title;
        this.rows = List.copyOf(rows);
    }

    public static Builder titled(String title) {
        return new Builder(title);
    }

    public String getTitle() {
        return title;
    }

    /** One text line per row, e.g. "1. Register   2. Login   3. Forgot password". */
    public List<String> getLines() {
        return rows.stream()
                .map(row -> row.stream().map(MenuOption::display).collect(Collectors.joining(OPTION_SEPARATOR)))
                .toList();
    }

    public Optional<MenuOption> findOption(String key) {
        return rows.stream().flatMap(List::stream).filter(option -> option.key().equals(key)).findFirst();
    }

    /** Fluent builder of {@link Menu}. */
    public static final class Builder {

        private final String title;
        private final List<List<MenuOption>> rows = new ArrayList<>();

        private Builder(String title) {
            this.title = title;
        }

        public Builder row(MenuOption... options) {
            rows.add(List.copyOf(Arrays.asList(options)));
            return this;
        }

        public Menu build() {
            return new Menu(title, rows);
        }
    }
}
