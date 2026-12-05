package org.example.model.filter;

import org.example.model.Product;
import org.example.model.Rating;
import org.example.model.exception.ValidationException;

/**
 * Accepts products whose average rating is at least the given value.
 */
public final class MinimumRatingCriterion implements ProductCriterion {

    private final double minRating;

    public MinimumRatingCriterion(double minRating) {
        if (minRating < Rating.MIN_VALUE || minRating > Rating.MAX_VALUE) {
            throw new ValidationException("minimum rating must be between "
                    + Rating.MIN_VALUE + " and " + Rating.MAX_VALUE);
        }
        this.minRating = minRating;
    }

    @Override
    public boolean isSatisfiedBy(Product product) {
        return product.getAverageRating() >= minRating;
    }
}
