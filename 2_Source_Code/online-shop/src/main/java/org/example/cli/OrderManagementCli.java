package org.example.cli;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.example.model.OrderStatus;
import org.example.service.OrderManagementService;
import org.example.service.dto.ManagerOrderView;

/**
 * Manager screens to inspect all orders (payment data is masked).
 */
public class OrderManagementCli {

    private final ConsoleIO io;
    private final OrderManagementService orderManagementService;
    private final ConsoleFormatter formatter;
    private final SessionContext sessionContext;

    public OrderManagementCli(ConsoleIO io, OrderManagementService orderManagementService, ConsoleFormatter formatter,
                              SessionContext sessionContext) {
        this.io = io;
        this.orderManagementService = orderManagementService;
        this.formatter = formatter;
        this.sessionContext = sessionContext;
    }

    public void showAllOrders() {
        io.printHeader("All orders");
        List<ManagerOrderView> orders = orderManagementService.getAllOrders(sessionContext.getCurrentUserId());
        printRows(orders);
    }

    public void filterOrdersByStatus() {
        io.printHeader("Orders by status");
        Optional<OrderStatus> status = io.chooseFrom("Which status?", Arrays.asList(OrderStatus.values()),
                OrderStatus::name);
        if (status.isPresent()) {
            printRows(orderManagementService.filterOrdersByStatus(sessionContext.getCurrentUserId(), status.get()));
        }
    }

    public void showOrderDetails() {
        io.printHeader("Order details");
        Optional<ManagerOrderView> chosen = io.chooseFrom("Which order?",
                orderManagementService.getAllOrders(sessionContext.getCurrentUserId()), this::formatRow);
        chosen.ifPresent(view -> io.printLine(formatter.formatManagerOrder(view)));
    }

    private void printRows(List<ManagerOrderView> orders) {
        if (orders.isEmpty()) {
            io.printLine("No orders found.");
        }
        orders.forEach(view -> io.printLine("  " + formatRow(view)));
    }

    private String formatRow(ManagerOrderView view) {
        return String.format("#%s  %-16s %s  %s", formatter.shortId(view.orderId()), view.status(),
                formatter.formatMoney(view.totalAmount()), view.customerName());
    }
}
