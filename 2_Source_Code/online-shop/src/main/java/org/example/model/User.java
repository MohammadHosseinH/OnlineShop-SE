package org.example.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.example.model.exception.ResourceNotFoundException;
import org.example.model.exception.ValidationException;

/**
 * A registered account: either a customer or a shop manager.
 * Invariant: at least one of e-mail / phone number is present.
 */
public class User {

    private final String id = UUID.randomUUID().toString();
    private String fullName;
    private Email email;
    private PhoneNumber phone;
    private String passwordHash;
    private final UserRole role;
    private boolean active = true;
    private final LocalDateTime createdAt = LocalDateTime.now();
    private final List<Address> addresses = new ArrayList<>();

    public User(String fullName, Email email, PhoneNumber phone, String passwordHash, UserRole role) {
        requireContact(email, phone);
        this.fullName = fullName == null ? "" : fullName.trim();
        this.email = email;
        this.phone = phone;
        this.passwordHash = Validations.requireNotBlank(passwordHash, "password");
        this.role = Validations.requireNonNull(role, "role");
    }

    public void activate() {
        this.active = true;
    }

    public void deactivate() {
        this.active = false;
    }

    public boolean isActive() {
        return active;
    }

    public boolean isManager() {
        return role == UserRole.MANAGER;
    }

    public boolean isCustomer() {
        return role == UserRole.CUSTOMER;
    }

    /** True when the identifier is this user's e-mail address or phone number. */
    public boolean matchesIdentifier(String identifier) {
        if (identifier == null || identifier.isBlank()) {
            return false;
        }
        String trimmed = identifier.trim();
        String compactPhone = trimmed.replaceAll("[\\s-]", "");
        boolean emailMatches = email != null && email.getValue().equalsIgnoreCase(trimmed);
        boolean phoneMatches = phone != null && phone.getValue().equals(compactPhone);
        return emailMatches || phoneMatches;
    }

    public void updateProfile(String fullName, Email email, PhoneNumber phone) {
        requireContact(email, phone);
        this.fullName = Validations.requireNotBlank(fullName, "full name");
        this.email = email;
        this.phone = phone;
    }

    public void changePasswordHash(String newPasswordHash) {
        this.passwordHash = Validations.requireNotBlank(newPasswordHash, "password");
    }

    public void addAddress(Address address) {
        Validations.requireNonNull(address, "address");
        if (address.isDefault()) {
            ensureSingleDefault(address);
        }
        addresses.add(address);
    }

    /** Makes the given address the only default one. */
    public void makeDefaultAddress(String addressId) {
        Address address = findAddress(addressId)
                .orElseThrow(() -> new ResourceNotFoundException("Address not found"));
        address.markAsDefault();
        ensureSingleDefault(address);
    }

    public void removeAddress(String addressId) {
        boolean removed = addresses.removeIf(address -> address.getId().equals(addressId));
        if (!removed) {
            throw new ResourceNotFoundException("Address not found");
        }
    }

    public Optional<Address> findAddress(String addressId) {
        return addresses.stream().filter(address -> address.getId().equals(addressId)).findFirst();
    }

    public List<Address> getAddresses() {
        return Collections.unmodifiableList(addresses);
    }

    public String getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public Email getEmail() {
        return email;
    }

    public PhoneNumber getPhone() {
        return phone;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public UserRole getRole() {
        return role;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    private void ensureSingleDefault(Address newDefault) {
        for (Address address : addresses) {
            if (address != newDefault) {
                address.unmarkDefault();
            }
        }
    }

    private static void requireContact(Email email, PhoneNumber phone) {
        if (email == null && phone == null) {
            throw new ValidationException("either an e-mail or a phone number is required");
        }
    }
}
