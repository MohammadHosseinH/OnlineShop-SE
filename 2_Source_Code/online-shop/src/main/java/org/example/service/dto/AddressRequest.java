package org.example.service.dto;

/** Raw address input used for adding and editing addresses. */
public record AddressRequest(String title, String recipientName, String phone, String country,
                             String city, String street, String postalCode,
                             boolean defaultAddress) {
}
