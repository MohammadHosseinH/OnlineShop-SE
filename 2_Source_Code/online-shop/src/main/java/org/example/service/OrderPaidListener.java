package org.example.service;

import org.example.model.Order;

/**
 * Reacts after an order has been paid successfully (for example by reducing stock).
 * New reactions are added as new listeners, without changing {@link PaymentService} (OCP).
 */
@FunctionalInterface
public interface OrderPaidListener {

    void onOrderPaid(Order order);
}
