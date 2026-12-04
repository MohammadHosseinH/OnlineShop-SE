package org.example.service.dto;

/** Raw review input. */
public record ReviewRequest(int rating, String text) {
}
