package org.example.cli;

import java.io.InputStream;
import java.io.PrintStream;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;
import java.util.function.Function;

/**
 * Terminal input / output primitives. Keeps all Scanner and System.out usage in one place.
 */
public class ConsoleIO {

    private static final String BACK_OPTION = "0";

    private final Scanner scanner;
    private final PrintStream out;

    public ConsoleIO(InputStream in, PrintStream out) {
        this.scanner = new Scanner(in);
        this.out = out;
    }

    public String readLine(String prompt) {
        out.print(prompt + ": ");
        if (!scanner.hasNextLine()) {
            throw new IllegalStateException("Input stream closed");
        }
        return scanner.nextLine().trim();
    }

    public int readInt(String prompt) {
        while (true) {
            String line = readLine(prompt);
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                printError("Please enter a whole number");
            }
        }
    }

    public int readIntInRange(String prompt, int min, int max) {
        while (true) {
            int value = readInt(prompt);
            if (value >= min && value <= max) {
                return value;
            }
            printError("Please enter a number between " + min + " and " + max);
        }
    }

    public BigDecimal readDecimal(String prompt) {
        while (true) {
            BigDecimal value = readOptionalDecimal(prompt);
            if (value != null) {
                return value;
            }
            printError("A value is required");
        }
    }

    /** Returns null when the user just presses Enter. */
    public BigDecimal readOptionalDecimal(String prompt) {
        while (true) {
            String line = readLine(prompt + " (Enter to skip)");
            if (line.isEmpty()) {
                return null;
            }
            try {
                return new BigDecimal(line);
            } catch (NumberFormatException e) {
                printError("Please enter a valid number");
            }
        }
    }

    public boolean readYesNo(String prompt) {
        while (true) {
            String line = readLine(prompt + " (y/n)").toLowerCase();
            if (line.equals("y") || line.equals("yes")) {
                return true;
            }
            if (line.equals("n") || line.equals("no")) {
                return false;
            }
            printError("Please answer y or n");
        }
    }

    /** Shows a numbered list and returns the chosen element, or empty when the user goes back. */
    public <T> Optional<T> chooseFrom(String title, List<T> items, Function<T, String> renderer) {
        if (items.isEmpty()) {
            printLine("Nothing to show.");
            return Optional.empty();
        }
        printLine(title);
        for (int i = 0; i < items.size(); i++) {
            printLine(String.format("  %2d. %s", i + 1, renderer.apply(items.get(i))));
        }
        printLine("   " + BACK_OPTION + ". Back");
        int choice = readIntInRange("Choose", 0, items.size());
        return choice == 0 ? Optional.empty() : Optional.of(items.get(choice - 1));
    }

    public void printLine(String message) {
        out.println(message);
    }

    public void printHeader(String title) {
        out.println();
        out.println("=== " + title + " ===");
    }

    public void printSuccess(String message) {
        out.println("[OK] " + message);
    }

    public void printError(String message) {
        out.println("[ERROR] " + message);
    }
}
