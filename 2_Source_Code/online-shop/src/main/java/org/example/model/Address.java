package org.example.model;

import java.util.UUID;

/**
 * A saved shipping address of a user.
 */
public class Address {

    private final String id = UUID.randomUUID().toString();
    private String title;
    private AddressDetails details;
    private boolean defaultAddress;

    public Address(String title, AddressDetails details, boolean defaultAddress) {
        this.title = Validations.requireNotBlank(title, "address title");
        this.details = Validations.requireNonNull(details, "address details");
        this.defaultAddress = defaultAddress;
    }

    public void update(String title, AddressDetails details) {
        this.title = Validations.requireNotBlank(title, "address title");
        this.details = Validations.requireNonNull(details, "address details");
    }

    public void markAsDefault() {
        this.defaultAddress = true;
    }

    public void unmarkDefault() {
        this.defaultAddress = false;
    }

    public boolean isDefault() {
        return defaultAddress;
    }

    public AddressDetails getDetails() {
        return details;
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }
}
