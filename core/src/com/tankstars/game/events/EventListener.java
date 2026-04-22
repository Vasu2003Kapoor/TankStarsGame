package com.tankstars.game.events;

/**
 * Functional interface for receiving game events.
 * Implements the Observer pattern.
 */
public interface EventListener {
    void onEvent(GameEvent event);
}
