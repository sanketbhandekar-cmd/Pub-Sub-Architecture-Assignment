package com.example.user_registration.broker;

import jakarta.annotation.PreDestroy;
import org.springframework.stereotype.Component;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * In-memory Pub/Sub broker built on {@link PropertyChangeSupport} that fans out
 * published events asynchronously to all subscribers registered for a topic.
 */
@Component
public class InMemoryEventBroker {

    private final PropertyChangeSupport support = new PropertyChangeSupport(this);
    private final ExecutorService executor = Executors.newCachedThreadPool();

    /**
     * Registers a subscriber listener for the given topic.
     */
    public void subscribe(String topic, PropertyChangeListener listener) {
        support.addPropertyChangeListener(topic, listener);
    }

    /**
     * Publishes an event payload to a topic and fans it out asynchronously to all listeners.
     */
    public void publish(String topic, Object eventPayload) {
        PropertyChangeListener[] listeners = support.getPropertyChangeListeners(topic);
        for (PropertyChangeListener listener : listeners) {
            executor.submit(() -> {
                PropertyChangeEvent event = new PropertyChangeEvent(this, topic, null, eventPayload);
                listener.propertyChange(event);
            });
        }
    }

    @PreDestroy
    public void shutdown() {
        executor.shutdown();
    }
}
