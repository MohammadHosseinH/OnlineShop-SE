package org.example.service;

import java.util.List;

import org.example.model.Order;
import org.example.model.OrderItem;
import org.example.model.Product;
import org.example.model.Rating;
import org.example.model.Review;
import org.example.model.User;
import org.example.model.exception.BusinessRuleException;
import org.example.repository.ProductRepository;
import org.example.service.dto.ReviewRequest;

/**
 * Product reviews and ratings; only buyers may review.
 */
public class ReviewService {

    private final ProductRepository productRepository;
    private final OrderService orderService;
    private final AccessGuard accessGuard;

    public ReviewService(ProductRepository productRepository, OrderService orderService,
                         AccessGuard accessGuard) {
        this.productRepository = productRepository;
        this.orderService = orderService;
        this.accessGuard = accessGuard;
    }

    public Review submitReview(String customerId, String productId, ReviewRequest request) {
        User customer = accessGuard.requireCustomer(customerId);
        Product product = productRepository.getById(productId);
        if (!orderService.hasCustomerPurchased(customerId, productId)) {
            throw new BusinessRuleException("Only customers who bought this product can review it");
        }
        Review review = new Review(customer, request.text(), new Rating(request.rating()));
        product.addReview(review);
        return review;
    }

    public List<Review> getReviews(String productId) {
        return productRepository.getById(productId).getReviews();
    }

    public double getAverageRating(String productId) {
        return productRepository.getById(productId).getAverageRating();
    }

    /** Products the customer bought (paid orders) and may therefore review. */
    public List<Product> getReviewableProducts(String customerId) {
        accessGuard.requireCustomer(customerId);
        return orderService.getCustomerOrders(customerId).stream()
                .filter(Order::isPaid)
                .flatMap(order -> order.getItems().stream())
                .map(OrderItem::getProductId)
                .distinct()
                .map(productRepository::getById)
                .toList();
    }
}
