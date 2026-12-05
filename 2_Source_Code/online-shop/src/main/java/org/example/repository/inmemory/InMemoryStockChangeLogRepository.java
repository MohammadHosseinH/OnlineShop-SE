package org.example.repository.inmemory;

import org.example.model.StockChangeLog;
import org.example.repository.StockChangeLogRepository;

/**
 * In-memory {@link StockChangeLogRepository}; data lives as long as the application runs.
 */
public class InMemoryStockChangeLogRepository extends InMemoryRepository<StockChangeLog> implements StockChangeLogRepository {

    public InMemoryStockChangeLogRepository() {
        super(StockChangeLog::getId);
    }
}
