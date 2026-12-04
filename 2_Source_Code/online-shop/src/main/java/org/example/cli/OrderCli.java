package org.example.cli;

import java.util.List;
import java.util.Optional;

import org.example.model.Order;
import org.example.service.OrderService;

/**
 * Terminal screens for the customer's order history.
 */
public class OrderCli {

    private final ConsoleIO io;
    private final OrderService orderService;
    private final CheckoutCli checkoutCli;
    private final ConsoleFormatter formatter;
    private final SessionContext sessionContext;

    public OrderCli(ConsoleIO io, OrderService orderService, CheckoutCli checkoutCli,
                    ConsoleFormatter formatter, SessionContext sessionContext) {
        this.io = io;
        this.orderService = orderService;
        this.checkoutCli = checkoutCli;
        this.formatter = formatter;
        this.sessionContext = sessionContext;
    }

    public void showOrderHistory() {
        io.printHeader("My orders");
        List<Order> orders = orderService.getCustomerOrders(sessionContext.getCurrentUserId());
        if (orders.isEmpty()) {
            io.printLine("You have no orders yet.");
        }
        orders.forEach(order -> io.printLine("  " + formatter.formatOrderRow(order)));
    }

    /** Shows one order and offers to pay it again when it is still payable. */
    public void showOrderDetails() {
        io.printHeader("Order details");
        Optional<Order> chosen = io.chooseFrom("Which order?",
                orderService.getCustomerOrders(sessionContext.getCurrentUserId()), formatter::formatOrderRow);
        if (chosen.isEmpty()) {
            return;
        }
        Order order = chosen.get();
        io.printLine(formatter.formatOrderDetails(order));
        if (order.canBePaid() && io.readYesNo("This order is not paid. Pay now?")) {
            checkoutCli.payForOrder(order.getId());
        }
    }
}
