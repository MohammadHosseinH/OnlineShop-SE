package org.example.service;

import org.example.model.Order;
import org.example.model.exception.BusinessRuleException;

/**
 * Checks, before a payment starts, that every item of the order can still be delivered.
 */
public interface StockAvailabilityChecker {

    /**
     * @throws BusinessRuleException when a product is inactive or has too little stock
     */
    void ensureStockAvailable(Order order);
}
