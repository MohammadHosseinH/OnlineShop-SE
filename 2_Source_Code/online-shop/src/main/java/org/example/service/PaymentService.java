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
 */
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final OrderService orderService;
    private final StockService stockService;
    private final PaymentGateway paymentGateway;

    public PaymentService(PaymentRepository paymentRepository, OrderService orderService,
                          StockService stockService, PaymentGateway paymentGateway) {
        this.paymentRepository = paymentRepository;
        this.orderService = orderService;
        this.stockService = stockService;
        this.paymentGateway = paymentGateway;
    }

    /** Starts one payment attempt; the returned payment is SUCCESSFUL or FAILED. */
    public Payment payOrder(String customerId, String orderId) {
        Order order = orderService.getOrderDetails(customerId, orderId);
        if (!order.canBePaid()) {
            throw new BusinessRuleException("This order is already paid");
        }
        stockService.ensureStockAvailable(order);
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
        stockService.reduceStockForOrder(order);
    }

    private void failPayment(Order order, Payment payment, String reason) {
        payment.markFailed(reason);
        order.markPaymentFailed();
    }
}
