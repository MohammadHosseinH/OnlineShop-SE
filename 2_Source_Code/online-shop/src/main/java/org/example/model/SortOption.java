package org.example.model;

import java.util.Comparator;

/**
 * Sorting strategies available when listing products.
 */
public enum SortOption {
    CHEAPEST("Cheapest first",
            Comparator.comparing((Product p) -> p.getPrice().getAmount())),
    MOST_EXPENSIVE("Most expensive first",
            Comparator.comparing((Product p) -> p.getPrice().getAmount()).reversed()),
    NEWEST("Newest first",
            Comparator.comparing(Product::getCreatedAt).reversed()),
    MOST_POPULAR("Most popular (best selling)",
            Comparator.comparingInt(Product::getSalesCount).reversed()),
    HIGHEST_RATED("Highest rated",
            Comparator.comparingDouble(Product::getAverageRating).reversed());

    private final String displayName;
    private final Comparator<Product> comparator;

    SortOption(String displayName, Comparator<Product> comparator) {
        this.displayName = displayName;
        this.comparator = comparator;
    }

    public Comparator<Product> getComparator() {
        return comparator;
    }

    public String getDisplayName() {
        return displayName;
    }
}
