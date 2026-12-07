package com.alexu.cse223.labyrinth.domain.events;

/** Abstraction for registering observers and delivering domain events. */
public interface GameEventPublisher {
    /** Registers an interested observer. */
    void subscribe(GameEventObserver observer);

    /** Publishes a non-null domain event. */
    void publish(GameEvent event);
}
