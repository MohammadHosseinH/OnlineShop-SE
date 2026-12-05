package org.example.repository;

import java.util.List;

import org.example.model.StockChangeLog;

/**
 * Storage abstraction for {@link StockChangeLog} entities.
 */
public interface StockChangeLogRepository extends Repository<StockChangeLog> {

    /** Stock changes of one product, oldest first. */
    default List<StockChangeLog> findByProductId(String productId) {
        return findAll().stream().filter(log -> log.getProduct().getId().equals(productId)).toList();
    }
}
