package org.example.model;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * A customer's text feedback and rating for a product.
 */
public class Review {

    private static final int MAX_TEXT_LENGTH = 1000;

    private final String id = UUID.randomUUID().toString();
    private final User author;
    private final String text;
    private final Rating rating;
    private final LocalDateTime createdAt = LocalDateTime.now();

    public Review(User author, String text, Rating rating) {
        this.author = Validations.requireNonNull(author, "author");
        String trimmed = Validations.requireNotBlank(text, "review text");
        this.text = Validations.requireMaxLength(trimmed, MAX_TEXT_LENGTH, "review text");
        this.rating = Validations.requireNonNull(rating, "rating");
    }

    /** Public name that hides personal data, e.g. "Ali R.". */
    public String getAuthorDisplayName() {
        String[] parts = author.getFullName().trim().split("\\s+");
        if (parts[0].isEmpty()) {
            return "Customer";
        }
        if (parts.length == 1) {
            return parts[0];
        }
        return parts[0] + " " + parts[parts.length - 1].charAt(0) + ".";
    }

    public String getText() {
        return text;
    }

    public Rating getRating() {
        return rating;
    }

    public String getId() {
        return id;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
