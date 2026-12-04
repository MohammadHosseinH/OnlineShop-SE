package org.example.service.dto;

import java.util.List;

import org.example.model.AddressDetails;
import org.example.model.Money;
import org.example.model.OrderItem;

/** What the customer reviews before confirming an order. */
public record CheckoutSummary(List<OrderItem> items, AddressDetails shippingAddress,
                              int totalItemCount, Money finalAmount) {
}
