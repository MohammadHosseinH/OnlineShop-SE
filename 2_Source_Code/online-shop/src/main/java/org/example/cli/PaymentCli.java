package org.example.cli;

import org.example.model.Payment;
import org.example.service.PaymentService;

/**
 * Terminal screen that pays an order. Used right after checkout and from the order details.
 */
public class PaymentCli {

    private final ConsoleIO io;
    private final PaymentService paymentService;
    private final SessionContext sessionContext;

    public PaymentCli(ConsoleIO io, PaymentService paymentService, SessionContext sessionContext) {
        this.io = io;
        this.paymentService = paymentService;
        this.sessionContext = sessionContext;
    }

    public void payForOrder(String orderId) {
        Payment payment = paymentService.payOrder(sessionContext.getCurrentUserId(), orderId);
        if (payment.isSuccessful()) {
            io.printSuccess("Payment confirmed. Reference: " + payment.getMaskedTransactionId());
        } else {
            io.printError("Payment failed: " + payment.getFailureReason()
                    + ". You can try again from 'Order details / pay'.");
        }
    }
}
