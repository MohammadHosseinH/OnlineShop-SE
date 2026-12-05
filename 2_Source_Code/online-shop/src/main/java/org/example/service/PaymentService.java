package org.example.service;

import java.util.List;

import org.example.model.Order;
import org.example.model.Payment;
import org.example.model.PaymentResult;
import org.example.model.exception.BusinessRuleException;
import org.example.repository.PaymentRepository;
import org.example.service.dto.PaymentRequest;

/**
 * Pays orders through the payment gateway and applies the gateway's answer.
 * It depends only on abstractions for stock checks and for what happens after a
 * successful payment (DIP), so new post-payment steps need no change here (OCP).
 */
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final OrderService orderService;
    private final StockAvailabilityChecker stockAvailabilityChecker;
    private final PaymentGateway paymentGateway;
    private final List<OrderPaidListener> orderPaidListeners;

    public PaymentService(PaymentRepository paymentRepository, OrderService orderService,
                          StockAvailabilityChecker stockAvailabilityChecker, PaymentGateway paymentGateway,
                          List<OrderPaidListener> orderPaidListeners) {
        this.paymentRepository = paymentRepository;
        this.orderService = orderService;
        this.stockAvailabilityChecker = stockAvailabilityChecker;
        this.paymentGateway = paymentGateway;
        this.orderPaidListeners = List.copyOf(orderPaidListeners);
    }

    /** Starts one payment attempt; the returned payment is SUCCESSFUL or FAILED. */
    public Payment payOrder(String customerId, String orderId) {
        Order order = orderService.getOrderDetails(customerId, orderId);
        if (!order.canBePaid()) {
            throw new BusinessRuleException("This order is already paid");
        }
        stockAvailabilityChecker.ensureStockAvailable(order);
        Payment payment = new Payment(order.getId(), order.getTotalAmount());
        order.addPayment(payment);
        paymentRepository.save(payment);
        PaymentResult result = paymentGateway.process(
                new PaymentRequest(order.getId(), customerId, order.getTotalAmount()));
        applyGatewayResult(order, payment, result);
        return payment;
    }

    public List<Payment> getPaymentsForOrder(String customerId, String orderId) {
        return orderService.getOrderDetails(customerId, orderId).getPayments();
    }

    private void applyGatewayResult(Order order, Payment payment, PaymentResult result) {
        if (!result.isSuccess()) {
            failPayment(order, payment, result.getMessage());
            return;
        }
        if (!payment.amountMatches(result.getPaidAmount())) {
            failPayment(order, payment, "Paid amount does not match the order amount");
            return;
        }
        payment.markSuccessful(result.getTransactionId());
        order.markAsPaid();
        orderPaidListeners.forEach(listener -> listener.onOrderPaid(order));
    }

    private void failPayment(Order order, Payment payment, String reason) {
        payment.markFailed(reason);
        order.markPaymentFailed();
    }
}
