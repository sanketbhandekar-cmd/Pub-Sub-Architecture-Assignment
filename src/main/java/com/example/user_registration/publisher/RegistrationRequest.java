package com.example.user_registration.publisher;

/**
 * Request payload submitted by the frontend to register a new user.
 */
public record RegistrationRequest(String name, String email) {
}
