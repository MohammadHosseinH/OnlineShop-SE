package org.example.cli;

import java.util.List;
import java.util.Optional;

import org.example.model.Product;
import org.example.model.Review;
import org.example.service.ReviewService;
import org.example.service.dto.ReviewRequest;

/**
 * Terminal screens for product reviews and ratings.
 */
public class ReviewCli {

    private final ConsoleIO io;
    private final ReviewService reviewService;
    private final ConsoleFormatter formatter;
    private final SessionContext sessionContext;

    public ReviewCli(ConsoleIO io, ReviewService reviewService, ConsoleFormatter formatter,
                     SessionContext sessionContext) {
        this.io = io;
        this.reviewService = reviewService;
        this.formatter = formatter;
        this.sessionContext = sessionContext;
    }

    public void writeReview() {
        io.printHeader("Review a product");
        List<Product> products = reviewService.getReviewableProducts(sessionContext.getCurrentUserId());
        Optional<Product> chosen = io.chooseFrom("Products you bought", products, Product::getName);
        if (chosen.isPresent()) {
            int rating = io.readIntInRange("Rating (1-5)", 1, 5);
            String text = io.readLine("Your review");
            reviewService.submitReview(sessionContext.getCurrentUserId(), chosen.get().getId(),
                    new ReviewRequest(rating, text));
            io.printSuccess("Thank you for your review!");
        }
    }

    public void showReviews(String productId) {
        List<Review> reviews = reviewService.getReviews(productId);
        io.printLine(String.format("Average rating: %.1f (%d review(s))",
                reviewService.getAverageRating(productId), reviews.size()));
        reviews.forEach(review -> io.printLine("  " + formatter.formatReview(review)));
    }
}
