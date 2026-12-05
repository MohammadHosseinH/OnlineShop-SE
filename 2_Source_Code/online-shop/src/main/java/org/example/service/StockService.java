package org.example.service;

import java.util.List;

import org.example.model.Order;
import org.example.model.OrderItem;
import org.example.model.Product;
import org.example.model.StockChangeLog;
import org.example.model.StockChangeReason;
import org.example.model.exception.BusinessRuleException;
import org.example.repository.ProductRepository;
import org.example.repository.StockChangeLogRepository;

/**
 * Stock queries and changes; every change is recorded through the
 * {@link StockChangeLogRepository} abstraction.
 */
public class StockService implements StockAvailabilityChecker, OrderPaidListener {

    private static final String SYSTEM_ACTOR = "SYSTEM";

    private final StockChangeLogRepository stockLogRepository;
    private final ProductRepository productRepository;
    private final AccessGuard accessGuard;

    public StockService(StockChangeLogRepository stockLogRepository, ProductRepository productRepository,
                        AccessGuard accessGuard) {
        this.stockLogRepository = stockLogRepository;
        this.productRepository = productRepository;
        this.accessGuard = accessGuard;
    }

    public int getStockLevel(String managerId, String productId) {
        accessGuard.requireManager(managerId);
        return productRepository.getById(productId).getStockQuantity();
    }

    /** Applies a positive or negative stock change requested by a manager. */
    public StockChangeLog changeStock(String managerId, String productId, int delta) {
        accessGuard.requireManager(managerId);
        return applyChange(productRepository.getById(productId), delta, managerId,
                StockChangeReason.MANAGER_ADJUSTMENT);
    }

    public List<StockChangeLog> getStockHistory(String managerId, String productId) {
        accessGuard.requireManager(managerId);
        return stockLogRepository.findByProductId(productId);
    }

    /** Fails when any product of the order is inactive or has too little stock. */
    @Override
    public void ensureStockAvailable(Order order) {
        for (OrderItem item : order.getItems()) {
            Product product = productRepository.getById(item.getProductId());
            if (!product.isActive() || !product.hasEnoughStock(item.getQuantity())) {
                throw new BusinessRuleException("'" + item.getProductName()
                        + "' is no longer available in the requested quantity");
            }
        }
    }

    /** Reduces stock and counts the sales of a paid order. */
    @Override
    public void onOrderPaid(Order order) {
        for (OrderItem item : order.getItems()) {
            Product product = productRepository.getById(item.getProductId());
            applyChange(product, -item.getQuantity(), SYSTEM_ACTOR, StockChangeReason.ORDER_PAYMENT);
            product.increaseSalesCount(item.getQuantity());
        }
    }

    private StockChangeLog applyChange(Product product, int delta, String actor, StockChangeReason reason) {
        int previousLevel = product.getStockQuantity();
        product.adjustStock(delta);
        StockChangeLog log = new StockChangeLog(product, actor, previousLevel,
                product.getStockQuantity(), reason);
        stockLogRepository.save(log);
        return log;
    }
}
