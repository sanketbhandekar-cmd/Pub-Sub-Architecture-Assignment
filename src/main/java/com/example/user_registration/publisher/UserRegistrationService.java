package com.example.user_registration.publisher;

import com.example.user_registration.broker.InMemoryEventBroker;
import com.example.user_registration.event.UserRegisteredEvent;
import org.springframework.stereotype.Service;

/**
 * Publisher service responsible for emitting {@code user.registered} events.
 */
@Service
public class UserRegistrationService {

    public static final String USER_REGISTERED_TOPIC = "user.registered";

    private final InMemoryEventBroker eventBroker;

    public UserRegistrationService(InMemoryEventBroker eventBroker) {
        this.eventBroker = eventBroker;
    }

    /**
     * Publishes a {@code user.registered} event and returns immediately without waiting for subscribers.
     */
    public UserRegisteredEvent registerUser(String name, String email) {
        UserRegisteredEvent event = UserRegisteredEvent.of(name.trim(), email.trim());
        System.out.printf("[Publisher - UserService] Publishing event %s (%s) on thread [%s]%n",
                event.eventType(), event.eventId(), Thread.currentThread().getName());
        eventBroker.publish(USER_REGISTERED_TOPIC, event);
        return event;
    }
}
