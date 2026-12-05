package org.example.service;

import org.example.model.Email;
import org.example.model.PhoneNumber;
import org.example.model.User;
import org.example.model.UserRole;
import org.example.repository.UserRepository;
import org.example.service.dto.RegistrationRequest;

/**
 * Creates new customer accounts.
 */
public class RegistrationService {

    private final UserRepository userRepository;
    private final ContactDetailsValidator contactValidator;
    private final PasswordPolicy passwordPolicy;
    private final PasswordEncoder passwordEncoder;

    public RegistrationService(UserRepository userRepository, ContactDetailsValidator contactValidator,
                               PasswordPolicy passwordPolicy, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.contactValidator = contactValidator;
        this.passwordPolicy = passwordPolicy;
        this.passwordEncoder = passwordEncoder;
    }

    /** Registers a new customer account identified by e-mail and/or phone number. */
    public User register(RegistrationRequest request) {
        passwordPolicy.validate(request.password());
        Email email = contactValidator.parseEmail(request.email());
        PhoneNumber phone = contactValidator.parsePhone(request.phone());
        contactValidator.requireUnique(email, phone, null);
        User user = new User(request.fullName(), email, phone,
                passwordEncoder.encode(request.password()), UserRole.CUSTOMER);
        userRepository.save(user);
        return user;
    }
}
