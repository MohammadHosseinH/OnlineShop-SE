package org.example.service;

import org.example.model.Email;
import org.example.model.PhoneNumber;
import org.example.model.User;
import org.example.repository.UserRepository;
import org.example.service.dto.ProfileUpdateRequest;

/**
 * Viewing and editing the profile of the logged-in user.
 */
public class ProfileService {

    private final UserRepository userRepository;
    private final ContactDetailsValidator contactValidator;

    public ProfileService(UserRepository userRepository, ContactDetailsValidator contactValidator) {
        this.userRepository = userRepository;
        this.contactValidator = contactValidator;
    }

    public User getProfile(String userId) {
        return userRepository.getById(userId);
    }

    public User updateProfile(String userId, ProfileUpdateRequest request) {
        User user = userRepository.getById(userId);
        Email email = contactValidator.parseEmail(request.email());
        PhoneNumber phone = contactValidator.parsePhone(request.phone());
        contactValidator.requireUnique(email, phone, userId);
        user.updateProfile(request.fullName(), email, phone);
        return user;
    }
}
