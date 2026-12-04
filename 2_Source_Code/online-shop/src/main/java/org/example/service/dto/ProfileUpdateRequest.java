package org.example.service.dto;

/** Raw profile-edit input. */
public record ProfileUpdateRequest(String fullName, String email, String phone) {
}
