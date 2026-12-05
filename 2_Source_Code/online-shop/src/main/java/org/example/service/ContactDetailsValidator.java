package org.example.service;

import org.example.model.Email;
import org.example.model.PhoneNumber;
import org.example.model.exception.BusinessRuleException;
import org.example.repository.UserRepository;

/**
 * Parses raw contact data and checks that it is not used by another account.
 * Shared by registration and profile editing.
 */
public class ContactDetailsValidator {

    private final UserRepository userRepository;

    public ContactDetailsValidator(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /** Converts raw text to an Email; blank text means "not provided" (null). */
    public Email parseEmail(String raw) {
        return raw == null || raw.isBlank() ? null : new Email(raw);
    }

    /** Converts raw text to a PhoneNumber; blank text means "not provided" (null). */
    public PhoneNumber parsePhone(String raw) {
        return raw == null || raw.isBlank() ? null : new PhoneNumber(raw);
    }

    /** Fails when the e-mail or phone number already belongs to another account. */
    public void requireUnique(Email email, PhoneNumber phone, String excludedUserId) {
        if (isEmailTaken(email, excludedUserId)) {
            throw new BusinessRuleException("This e-mail is already registered");
        }
        if (isPhoneTaken(phone, excludedUserId)) {
            throw new BusinessRuleException("This phone number is already registered");
        }
    }

    private boolean isEmailTaken(Email email, String excludedUserId) {
        return email != null && userRepository.findAll().stream()
                .anyMatch(user -> email.equals(user.getEmail()) && !user.getId().equals(excludedUserId));
    }

    private boolean isPhoneTaken(PhoneNumber phone, String excludedUserId) {
        return phone != null && userRepository.findAll().stream()
                .anyMatch(user -> phone.equals(user.getPhone()) && !user.getId().equals(excludedUserId));
    }
}
