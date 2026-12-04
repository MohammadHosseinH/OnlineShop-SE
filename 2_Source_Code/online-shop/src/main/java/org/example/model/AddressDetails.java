package org.example.model;

import java.util.Objects;

/**
 * Immutable postal data of an address. Also used as the shipping-address snapshot of an order.
 */
public final class AddressDetails {

    private final String recipientName;
    private final PhoneNumber phoneNumber;
    private final String country;
    private final String city;
    private final String street;
    private final String postalCode;

    public AddressDetails(String recipientName, PhoneNumber phoneNumber, String country,
                          String city, String street, String postalCode) {
        this.recipientName = Validations.requireNotBlank(recipientName, "recipient name");
        this.phoneNumber = Validations.requireNonNull(phoneNumber, "phone number");
        this.country = Validations.requireNotBlank(country, "country");
        this.city = Validations.requireNotBlank(city, "city");
        this.street = Validations.requireNotBlank(street, "street");
        this.postalCode = Validations.requireNotBlank(postalCode, "postal code");
    }

    public String getRecipientName() {
        return recipientName;
    }

    public PhoneNumber getPhoneNumber() {
        return phoneNumber;
    }

    public String getCountry() {
        return country;
    }

    public String getCity() {
        return city;
    }

    public String getStreet() {
        return street;
    }

    public String getPostalCode() {
        return postalCode;
    }

    public String toDisplayString() {
        return String.format("%s, %s, %s, %s (postal code %s), phone %s",
                recipientName, street, city, country, postalCode, phoneNumber);
    }

    @Override
    public boolean equals(Object other) {
        if (!(other instanceof AddressDetails that)) {
            return false;
        }
        return recipientName.equals(that.recipientName) && phoneNumber.equals(that.phoneNumber)
                && country.equals(that.country) && city.equals(that.city)
                && street.equals(that.street) && postalCode.equals(that.postalCode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(recipientName, phoneNumber, country, city, street, postalCode);
    }
}
