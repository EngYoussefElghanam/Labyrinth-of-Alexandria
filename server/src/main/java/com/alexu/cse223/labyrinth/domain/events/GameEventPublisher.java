package com.alexu.cse223.labyrinth.domain.events;

/** Abstraction for registering observers and delivering domain events. */
public interface GameEventPublisher {
    /**
     * Registers an observer for future events.
     *
     * @param observer non-null event recipient
     */
    void subscribe(GameEventObserver observer);

    /**
     * Delivers a non-null event to registered observers.
     *
     * @param event event to deliver
     */
    void publish(GameEvent event);
}
