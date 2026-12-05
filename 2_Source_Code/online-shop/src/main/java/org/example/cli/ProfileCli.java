package org.example.cli;

import java.util.List;
import java.util.Optional;

import org.example.model.Address;
import org.example.model.User;
import org.example.service.AddressService;
import org.example.service.ProfileService;
import org.example.service.dto.AddressRequest;
import org.example.service.dto.ProfileUpdateRequest;

/**
 * Terminal screens for the profile and the address book.
 */
public class ProfileCli {

    private final ConsoleIO io;
    private final ProfileService profileService;
    private final AddressService addressService;
    private final ConsoleFormatter formatter;
    private final SessionContext sessionContext;

    public ProfileCli(ConsoleIO io, ProfileService profileService, AddressService addressService,
                      ConsoleFormatter formatter, SessionContext sessionContext) {
        this.io = io;
        this.profileService = profileService;
        this.addressService = addressService;
        this.formatter = formatter;
        this.sessionContext = sessionContext;
    }

    public void showProfile() {
        io.printHeader("My profile");
        io.printLine(formatter.formatProfile(profileService.getProfile(sessionContext.getCurrentUserId())));
    }

    public void editProfile() {
        io.printHeader("Edit profile");
        User user = profileService.getProfile(sessionContext.getCurrentUserId());
        io.printLine("Current data:");
        io.printLine(formatter.formatProfile(user));
        String fullName = io.readLine("New full name");
        String email = io.readLine("New e-mail (optional)");
        String phone = io.readLine("New phone number (optional)");
        profileService.updateProfile(user.getId(), new ProfileUpdateRequest(fullName, email, phone));
        io.printSuccess("Profile updated.");
    }

    public void showAddressMenu() {
        io.printHeader("My addresses");
        List<Address> addresses = addressService.getAddresses(sessionContext.getCurrentUserId());
        addresses.forEach(address -> io.printLine("  - " + formatter.formatAddress(address)));
        if (addresses.isEmpty()) {
            io.printLine("You have no saved address.");
        }
        io.printLine("1. Add address   2. Edit address   3. Delete address   0. Back");
        switch (io.readLine("Choose")) {
            case "1" -> addAddress();
            case "2" -> editAddress();
            case "3" -> deleteAddress();
            default -> io.printLine("Back to main menu.");
        }
    }

    public void addAddress() {
        io.printHeader("Add address");
        addressService.addAddress(sessionContext.getCurrentUserId(), readAddressRequest());
        io.printSuccess("Address saved.");
    }

    public void editAddress() {
        Optional<Address> chosen = chooseOwnAddress("Which address do you want to edit?");
        if (chosen.isPresent()) {
            addressService.updateAddress(sessionContext.getCurrentUserId(), chosen.get().getId(),
                    readAddressRequest());
            io.printSuccess("Address updated.");
        }
    }

    public void deleteAddress() {
        Optional<Address> chosen = chooseOwnAddress("Which address do you want to delete?");
        if (chosen.isPresent()) {
            addressService.deleteAddress(sessionContext.getCurrentUserId(), chosen.get().getId());
            io.printSuccess("Address deleted.");
        }
    }

    private Optional<Address> chooseOwnAddress(String title) {
        return io.chooseFrom(title, addressService.getAddresses(sessionContext.getCurrentUserId()),
                formatter::formatAddress);
    }

    private AddressRequest readAddressRequest() {
        String title = io.readLine("Title (e.g. Home)");
        String recipient = io.readLine("Recipient name");
        String phone = io.readLine("Recipient phone");
        String country = io.readLine("Country");
        String city = io.readLine("City");
        String street = io.readLine("Street address");
        String postalCode = io.readLine("Postal code");
        boolean isDefault = io.readYesNo("Make this your default address?");
        return new AddressRequest(title, recipient, phone, country, city, street, postalCode, isDefault);
    }
}
