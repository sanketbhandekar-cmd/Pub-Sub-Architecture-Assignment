package com.example.user_registration.event;

import java.time.Instant;
import java.util.UUID;

/**
 * Event payload emitted when a new user registers on the platform.
 */
public record UserRegisteredEvent(
        String eventId,
        String eventType,
        String timestamp,
        String name,
        String email
) {
    /**
     * Creates a new {@code user.registered} event with a generated UUID and UTC timestamp.
     */
    public static UserRegisteredEvent of(String name, String email) {
        return new UserRegisteredEvent(
                UUID.randomUUID().toString(),
                "user.registered",
                Instant.now().toString(),
                name,
                email
        );
    }
}
