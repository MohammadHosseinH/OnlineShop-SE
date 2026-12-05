package org.example.cli;

import org.example.model.Product;
import org.example.model.Review;

/**
 * Text for products and their reviews.
 */
public class ProductFormatter {

    private final ConsoleFormatter base;

    public ProductFormatter(ConsoleFormatter base) {
        this.base = base;
    }

    public String formatProductRow(Product product) {
        String stock = product.getStockQuantity() > 0 ? "in stock: " + product.getStockQuantity() : "OUT OF STOCK";
        String status = product.isActive() ? "" : " [inactive]";
        return String.format("%-28s %10s   %-16s %s%s", product.getName(), base.formatMoney(product.getPrice()),
                stock, formatRating(product), status);
    }

    public String formatProductDetails(Product product) {
        return String.format("%s%nCategory: %s%nBrand:    %s%nPrice:    %s%nStock:    %d%nRating:   %s%nSold:     %d%n"
                        + "Images:   %s%nDescription: %s",
                product.getName(), product.getCategory().getName(),
                product.getBrand().isBlank() ? "-" : product.getBrand(),
                base.formatMoney(product.getPrice()), product.getStockQuantity(), formatRating(product),
                product.getSalesCount(),
                product.getDetails().getImageUrls().isEmpty() ? "-" : String.join(", ", product.getDetails().getImageUrls()),
                product.getDetails().getDescription().isBlank() ? "-" : product.getDetails().getDescription());
    }

    public String formatReview(Review review) {
        return String.format("%s - %d/5 (%s): %s", review.getAuthorDisplayName(),
                review.getRating().getValue(), base.formatDate(review.getCreatedAt()), review.getText());
    }

    private String formatRating(Product product) {
        return product.getReviewCount() == 0
                ? "no ratings"
                : String.format("%.1f/5 (%d)", product.getAverageRating(), product.getReviewCount());
    }
}
