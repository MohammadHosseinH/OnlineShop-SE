package org.example.service;

import java.util.List;

import org.example.model.Address;
import org.example.model.AddressDetails;
import org.example.model.PhoneNumber;
import org.example.model.User;
import org.example.model.exception.ResourceNotFoundException;
import org.example.service.dto.AddressRequest;

/**
 * Address book use cases of a customer.
 */
public class AddressService {

    private final AccessGuard accessGuard;

    public AddressService(AccessGuard accessGuard) {
        this.accessGuard = accessGuard;
    }

    public Address addAddress(String userId, AddressRequest request) {
        User user = accessGuard.requireCustomer(userId);
        Address address = new Address(request.title(), toDetails(request), request.defaultAddress());
        user.addAddress(address);
        return address;
    }

    public Address updateAddress(String userId, String addressId, AddressRequest request) {
        User user = accessGuard.requireCustomer(userId);
        Address address = findOwnAddress(user, addressId);
        address.update(request.title(), toDetails(request));
        if (request.defaultAddress()) {
            user.makeDefaultAddress(addressId);
        } else {
            address.unmarkDefault();
        }
        return address;
    }

    public void deleteAddress(String userId, String addressId) {
        accessGuard.requireCustomer(userId).removeAddress(addressId);
    }

    public List<Address> getAddresses(String userId) {
        return accessGuard.requireCustomer(userId).getAddresses();
    }

    public Address getAddress(String userId, String addressId) {
        return findOwnAddress(accessGuard.requireCustomer(userId), addressId);
    }

    private Address findOwnAddress(User user, String addressId) {
        return user.findAddress(addressId)
                .orElseThrow(() -> new ResourceNotFoundException("Address not found"));
    }

    private AddressDetails toDetails(AddressRequest request) {
        return new AddressDetails(request.recipientName(), new PhoneNumber(request.phone()),
                request.country(), request.city(), request.street(), request.postalCode());
    }
}
