package org.example.service;

import java.util.ArrayList;
import java.util.List;

import org.example.model.Order;
import org.example.model.OrderItem;
import org.example.model.Product;
import org.example.model.StockChangeLog;
import org.example.model.StockChangeReason;
import org.example.model.exception.BusinessRuleException;

/**
 * Stock queries and changes; every change is recorded in a log.
 */
public class StockService {

    private static final String SYSTEM_ACTOR = "SYSTEM";

    private final List<StockChangeLog> stockLogs = new ArrayList<>();
    private final ProductService productService;
    private final UserService userService;

    public StockService(ProductService productService, UserService userService) {
        this.productService = productService;
        this.userService = userService;
    }

    public int getStockLevel(String managerId, String productId) {
        userService.requireManager(managerId);
        return productService.getById(productId).getStockQuantity();
    }

    /** Applies a positive or negative stock change requested by a manager. */
    public StockChangeLog changeStock(String managerId, String productId, int delta) {
        userService.requireManager(managerId);
        return applyChange(productService.getById(productId), delta, managerId,
                StockChangeReason.MANAGER_ADJUSTMENT);
    }

    public List<StockChangeLog> getStockHistory(String managerId, String productId) {
        userService.requireManager(managerId);
        return stockLogs.stream()
                .filter(log -> log.getProduct().getId().equals(productId))
                .toList();
    }

    /** Fails when any product of the order is inactive or has too little stock. */
    public void ensureStockAvailable(Order order) {
        for (OrderItem item : order.getItems()) {
            Product product = productService.getById(item.getProductId());
            if (!product.isActive() || !product.hasEnoughStock(item.getQuantity())) {
                throw new BusinessRuleException("'" + item.getProductName()
                        + "' is no longer available in the requested quantity");
            }
        }
    }

    /** Reduces stock and counts the sales of a paid order. */
    public void reduceStockForOrder(Order order) {
        for (OrderItem item : order.getItems()) {
            Product product = productService.getById(item.getProductId());
            applyChange(product, -item.getQuantity(), SYSTEM_ACTOR, StockChangeReason.ORDER_PAYMENT);
            product.increaseSalesCount(item.getQuantity());
        }
    }

    private StockChangeLog applyChange(Product product, int delta, String actor, StockChangeReason reason) {
        int previousLevel = product.getStockQuantity();
        product.adjustStock(delta);
        StockChangeLog log = new StockChangeLog(product, actor, previousLevel,
                product.getStockQuantity(), reason);
        stockLogs.add(log);
        return log;
    }
}
