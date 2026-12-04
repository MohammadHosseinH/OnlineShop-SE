package org.example.service.dto;

import org.example.model.Money;

/** Request sent to the payment gateway. */
public record PaymentRequest(String orderId, String customerId, Money amount) {
}
