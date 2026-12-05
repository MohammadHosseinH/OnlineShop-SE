package org.example.cli;

import org.example.model.Address;
import org.example.model.User;

/**
 * Text for the profile and the address book. Never prints password data.
 */
public class UserFormatter {

    private final ConsoleFormatter base;

    public UserFormatter(ConsoleFormatter base) {
        this.base = base;
    }

    public String formatProfile(User user) {
        return String.format("Name:    %s%nE-mail:  %s%nPhone:   %s%nRole:    %s%nMember since: %s%nAddresses: %d",
                user.getFullName().isBlank() ? "(not set)" : user.getFullName(),
                user.getEmail() == null ? "(not set)" : user.getEmail(),
                user.getPhone() == null ? "(not set)" : user.getPhone(),
                user.getRole(), base.formatDate(user.getCreatedAt()), user.getAddresses().size());
    }

    public String formatAddress(Address address) {
        return String.format("%s%s: %s", address.getTitle(), address.isDefault() ? " [default]" : "",
                address.getDetails().toDisplayString());
    }
}
