package org.example.service.dto;

import java.time.LocalDateTime;
import java.util.List;

import org.example.model.AddressDetails;
import org.example.model.Money;
import org.example.model.OrderItem;
import org.example.model.OrderStatus;
import org.example.model.PaymentStatus;

/** Order data for managers: sensitive payment data is hidden (masked reference only). */
public record ManagerOrderView(String orderId, String customerName, List<OrderItem> items,
                               AddressDetails shippingAddress, Money totalAmount,
                               OrderStatus status, LocalDateTime createdAt,
                               PaymentStatus paymentStatus, String maskedPaymentReference) {
}
