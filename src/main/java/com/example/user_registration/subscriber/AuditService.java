package com.example.user_registration.subscriber;

import com.example.user_registration.broker.InMemoryEventBroker;
import com.example.user_registration.event.UserRegisteredEvent;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;

import java.beans.PropertyChangeEvent;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Subscriber 2: Listens for {@code user.registered} events and simulates audit logging.
 */
@Service
public class AuditService {

    private final InMemoryEventBroker eventBroker;
    private final Set<String> processedEventIds = ConcurrentHashMap.newKeySet();

    public AuditService(InMemoryEventBroker eventBroker) {
        this.eventBroker = eventBroker;
    }

    @PostConstruct
    public void subscribe() {
        eventBroker.subscribe("user.registered", this::onUserRegistered);
    }

    private void onUserRegistered(PropertyChangeEvent changeEvent) {
        if (changeEvent.getNewValue() instanceof UserRegisteredEvent event) {
            if (!processedEventIds.add(event.eventId())) {
                return;
            }
            System.out.printf("[Subscriber 2 - AuditService | %s] Logging: New user signed up at %s%n",
                    Thread.currentThread().getName(), event.timestamp());
        }
    }
}
