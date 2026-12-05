package org.example.model;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Immutable record of one stock change of a product.
 */
public class StockChangeLog {

    /** Actor recorded for changes made by the system itself (e.g. a paid order). */
    public static final String SYSTEM_ACTOR = "SYSTEM";

    private final String id = UUID.randomUUID().toString();
    private final Product product;
    private final String changedBy;
    private final int previousLevel;
    private final int delta;
    private final int newLevel;
    private final StockChangeReason reason;
    private final LocalDateTime changedAt = LocalDateTime.now();

    public StockChangeLog(Product product, String changedBy, int previousLevel,
                          int newLevel, StockChangeReason reason) {
        this.product = Validations.requireNonNull(product, "product");
        this.changedBy = Validations.requireNotBlank(changedBy, "changed by");
        this.previousLevel = Validations.requireNonNegative(previousLevel, "previous level");
        this.newLevel = Validations.requireNonNegative(newLevel, "new level");
        this.delta = newLevel - previousLevel;
        this.reason = Validations.requireNonNull(reason, "reason");
    }

    public Product getProduct() {
        return product;
    }

    public String getChangedBy() {
        return changedBy;
    }

    public boolean isSystemChange() {
        return SYSTEM_ACTOR.equals(changedBy);
    }

    public int getPreviousLevel() {
        return previousLevel;
    }

    public int getDelta() {
        return delta;
    }

    public int getNewLevel() {
        return newLevel;
    }

    public StockChangeReason getReason() {
        return reason;
    }

    public LocalDateTime getChangedAt() {
        return changedAt;
    }

    public String getId() {
        return id;
    }
}
