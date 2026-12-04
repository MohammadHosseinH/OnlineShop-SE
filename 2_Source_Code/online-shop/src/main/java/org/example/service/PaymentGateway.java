package org.example.service;

import org.example.model.PaymentResult;
import org.example.service.dto.PaymentRequest;

/**
 * Port to the external payment gateway.
 */
public interface PaymentGateway {

    PaymentResult process(PaymentRequest request);
}
