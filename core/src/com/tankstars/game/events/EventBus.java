package com.tankstars.game.events;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Simple publish/subscribe event bus.
 * Demonstrates the Observer pattern for decoupled communication.
 */
public class EventBus {

    private static EventBus instance;

    private final Map<Class<? extends GameEvent>, List<EventListener>> listeners = new HashMap<>();

    private EventBus() { }

    public static EventBus getInstance() {
        if (instance == null) {
            instance = new EventBus();
        }
        return instance;
    }

    /** Subscribe a listener to a specific event type. */
    public void subscribe(Class<? extends GameEvent> eventType, EventListener listener) {
        listeners.computeIfAbsent(eventType, k -> new ArrayList<>()).add(listener);
    }

    /** Unsubscribe a listener from a specific event type. */
    public void unsubscribe(Class<? extends GameEvent> eventType, EventListener listener) {
        List<EventListener> list = listeners.get(eventType);
        if (list != null) {
            list.remove(listener);
        }
    }

    /** Post an event to all subscribed listeners. */
    public void post(GameEvent event) {
        List<EventListener> list = listeners.get(event.getClass());
        if (list != null) {
            for (EventListener listener : list) {
                listener.onEvent(event);
            }
        }
    }

    /** Remove all subscriptions. Call on game exit. */
    public void clear() {
        listeners.clear();
    }
}
