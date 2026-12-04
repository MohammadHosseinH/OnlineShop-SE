package org.example.service.dto;

/** Raw registration input; either email or phone must be provided. */
public record RegistrationRequest(String fullName, String email, String phone, String password) {
}
