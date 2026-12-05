package org.example.cli;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import org.example.model.Money;

/**
 * Formatting primitives shared by every screen-specific formatter: money, dates and short ids.
 */
public class ConsoleFormatter {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static final int SHORT_ID_LENGTH = 8;

    public String formatMoney(Money money) {
        return money.toString();
    }

    public String formatDate(LocalDateTime dateTime) {
        return DATE_FORMAT.format(dateTime);
    }

    /** First characters of an id, enough for a human to recognise an order. */
    public String shortId(String id) {
        return id.substring(0, Math.min(SHORT_ID_LENGTH, id.length()));
    }
}
