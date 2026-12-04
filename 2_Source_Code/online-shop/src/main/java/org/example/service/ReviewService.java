package org.example.service;

import java.util.List;

import org.example.model.Order;
import org.example.model.OrderItem;
import org.example.model.Product;
import org.example.model.Rating;
import org.example.model.Review;
import org.example.model.User;
import org.example.model.exception.BusinessRuleException;
import org.example.service.dto.ReviewRequest;

/**
 * Product reviews and ratings; only buyers may review.
 */
public class ReviewService {

    private final ProductService productService;
    private final OrderService orderService;
    private final UserService userService;

    public ReviewService(ProductService productService, OrderService orderService,
                         UserService userService) {
        this.productService = productService;
        this.orderService = orderService;
        this.userService = userService;
    }

    public Review submitReview(String customerId, String productId, ReviewRequest request) {
        User customer = userService.requireCustomer(customerId);
        Product product = productService.getById(productId);
        if (!orderService.hasCustomerPurchased(customerId, productId)) {
            throw new BusinessRuleException("Only customers who bought this product can review it");
        }
        Review review = new Review(customer, request.text(), new Rating(request.rating()));
        product.addReview(review);
        return review;
    }

    public List<Review> getReviews(String productId) {
        return productService.getById(productId).getReviews();
    }

    public double getAverageRating(String productId) {
        return productService.getById(productId).getAverageRating();
    }

    /** Products the customer bought (paid orders) and may therefore review. */
    public List<Product> getReviewableProducts(String customerId) {
        userService.requireCustomer(customerId);
        return orderService.getCustomerOrders(customerId).stream()
                .filter(Order::isPaid)
                .flatMap(order -> order.getItems().stream())
                .map(OrderItem::getProductId)
                .distinct()
                .map(productService::getById)
                .toList();
    }
}
