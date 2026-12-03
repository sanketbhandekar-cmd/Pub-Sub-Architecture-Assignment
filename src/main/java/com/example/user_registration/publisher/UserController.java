package com.example.user_registration.publisher;

import com.example.user_registration.event.UserRegisteredEvent;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * REST controller handling user registration requests.
 */
@RestController
@RequestMapping("/api")
public class UserController {

    private final UserRegistrationService registrationService;

    public UserController(UserRegistrationService registrationService) {
        this.registrationService = registrationService;
    }

    @PostMapping("/register")
    public ResponseEntity<Map<String, String>> register(@RequestBody RegistrationRequest request) {
        if (request.name() == null || request.name().isBlank()
                || request.email() == null || request.email().isBlank()) {
            return ResponseEntity.badRequest().body(Map.of(
                    "error", "Both name and email are required."
            ));
        }

        UserRegisteredEvent event = registrationService.registerUser(request.name(), request.email());

        return ResponseEntity.accepted().body(Map.of(
                "message", "User registered successfully! Welcome email and audit logging are processing asynchronously.",
                "eventId", event.eventId(),
                "eventType", event.eventType(),
                "timestamp", event.timestamp()
        ));
    }
}
