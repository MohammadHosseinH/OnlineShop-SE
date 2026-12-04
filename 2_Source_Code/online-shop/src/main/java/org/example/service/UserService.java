package org.example.service;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

import org.example.model.Email;
import org.example.model.PhoneNumber;
import org.example.model.User;
import org.example.model.exception.AccessDeniedException;
import org.example.model.exception.BusinessRuleException;
import org.example.model.exception.ResourceNotFoundException;
import org.example.service.dto.ProfileUpdateRequest;

/**
 * Owns the in-memory user store and the profile use cases.
 */
public class UserService {

    private final Map<String, User> users = new LinkedHashMap<>();

    public void addUser(User user) {
        users.put(user.getId(), user);
    }

    public User getById(String userId) {
        User user = users.get(userId);
        if (user == null) {
            throw new ResourceNotFoundException("User not found");
        }
        return user;
    }

    public Optional<User> findByIdentifier(String identifier) {
        return users.values().stream().filter(user -> user.matchesIdentifier(identifier)).findFirst();
    }

    public boolean isEmailTaken(Email email, String excludedUserId) {
        return email != null && users.values().stream()
                .anyMatch(user -> email.equals(user.getEmail()) && !user.getId().equals(excludedUserId));
    }

    public boolean isPhoneTaken(PhoneNumber phone, String excludedUserId) {
        return phone != null && users.values().stream()
                .anyMatch(user -> phone.equals(user.getPhone()) && !user.getId().equals(excludedUserId));
    }

    public User getProfile(String userId) {
        return getById(userId);
    }

    public User updateProfile(String userId, ProfileUpdateRequest request) {
        User user = getById(userId);
        Email email = parseEmail(request.email());
        PhoneNumber phone = parsePhone(request.phone());
        requireUnique(email, phone, userId);
        user.updateProfile(request.fullName(), email, phone);
        return user;
    }

    public void changePassword(String userId, String newPasswordHash) {
        getById(userId).changePasswordHash(newPasswordHash);
    }

    public User requireCustomer(String userId) {
        User user = getById(userId);
        if (!user.isCustomer() || !user.isActive()) {
            throw new AccessDeniedException("This action is only available to active customers");
        }
        return user;
    }

    public User requireManager(String userId) {
        User user = getById(userId);
        if (!user.isManager() || !user.isActive()) {
            throw new AccessDeniedException("This action is only available to managers");
        }
        return user;
    }

    /** Converts raw text to an Email; blank text means "not provided" (null). */
    public static Email parseEmail(String raw) {
        return raw == null || raw.isBlank() ? null : new Email(raw);
    }

    /** Converts raw text to a PhoneNumber; blank text means "not provided" (null). */
    public static PhoneNumber parsePhone(String raw) {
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
}
