package org.example.cli;

import java.util.Optional;

import org.example.model.Product;
import org.example.model.StockChangeLog;
import org.example.service.ProductManagementService;
import org.example.service.StockService;

/**
 * Manager screens for stock levels and stock changes.
 */
public class StockManagementCli {

    private final ConsoleIO io;
    private final StockService stockService;
    private final ProductManagementService productManagementService;
    private final ProductFormatter productFormatter;
    private final StockFormatter stockFormatter;
    private final SessionContext sessionContext;

    public StockManagementCli(ConsoleIO io, StockService stockService,
                              ProductManagementService productManagementService,
                              ProductFormatter productFormatter, StockFormatter stockFormatter,
                              SessionContext sessionContext) {
        this.io = io;
        this.stockService = stockService;
        this.productManagementService = productManagementService;
        this.productFormatter = productFormatter;
        this.stockFormatter = stockFormatter;
        this.sessionContext = sessionContext;
    }

    public void showStock() {
        io.printHeader("Stock level");
        Optional<Product> chosen = chooseProduct();
        if (chosen.isPresent()) {
            int level = stockService.getStockLevel(sessionContext.getCurrentUserId(), chosen.get().getId());
            io.printLine("Stock of '" + chosen.get().getName() + "': " + level);
        }
    }

    public void changeStock() {
        io.printHeader("Change stock");
        Optional<Product> chosen = chooseProduct();
        if (chosen.isPresent()) {
            int delta = io.readInt("Stock change (+ adds, - removes)");
            StockChangeLog log = stockService.changeStock(sessionContext.getCurrentUserId(),
                    chosen.get().getId(), delta);
            io.printSuccess("New stock level: " + log.getNewLevel());
        }
    }

    public void showStockHistory() {
        io.printHeader("Stock history");
        Optional<Product> chosen = chooseProduct();
        if (chosen.isPresent()) {
            var history = stockService.getStockHistory(sessionContext.getCurrentUserId(), chosen.get().getId());
            if (history.isEmpty()) {
                io.printLine("No stock changes recorded yet.");
            }
            history.forEach(log -> io.printLine("  " + stockFormatter.formatStockLog(log)));
        }
    }

    private Optional<Product> chooseProduct() {
        return io.chooseFrom("Which product?", productManagementService.getAllProducts(sessionContext.getCurrentUserId()),
                productFormatter::formatProductRow);
    }
}
