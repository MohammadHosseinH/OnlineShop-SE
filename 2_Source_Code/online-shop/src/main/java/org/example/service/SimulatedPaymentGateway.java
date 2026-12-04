package org.example.service;

import java.util.UUID;

import org.example.model.PaymentResult;
import org.example.service.dto.PaymentRequest;

/**
 * In-memory gateway that approves every payment unless told to decline the next one.
 */
public class SimulatedPaymentGateway implements PaymentGateway {

    private static final String DECLINED_MESSAGE = "Payment was declined by the gateway";

    private boolean nextPaymentShouldFail;

    @Override
    public PaymentResult process(PaymentRequest request) {
        if (nextPaymentShouldFail) {
            nextPaymentShouldFail = false;
            return PaymentResult.failed(DECLINED_MESSAGE);
        }
        String transactionId = "TX-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        return PaymentResult.successful(transactionId, request.amount());
    }

    /** Makes the next call of {@link #process} fail (useful for demos and tests). */
    public void failNextPayment() {
        this.nextPaymentShouldFail = true;
    }
}
