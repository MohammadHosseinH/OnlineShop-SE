package org.example.cli;

import org.example.model.StockChangeLog;

/**
 * Text for stock-change history entries.
 */
public class StockFormatter {

    private final ConsoleFormatter base;

    public StockFormatter(ConsoleFormatter base) {
        this.base = base;
    }

    public String formatStockLog(StockChangeLog log) {
        return String.format("%s  %s: %d -> %d (%+d) by %s", base.formatDate(log.getChangedAt()),
                log.getReason(), log.getPreviousLevel(), log.getNewLevel(), log.getDelta(), actorLabel(log));
    }

    private String actorLabel(StockChangeLog log) {
        return log.isSystemChange() ? log.getChangedBy() : "manager " + base.shortId(log.getChangedBy());
    }
}
