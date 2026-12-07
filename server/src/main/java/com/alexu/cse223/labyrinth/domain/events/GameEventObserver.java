package com.alexu.cse223.labyrinth.domain.events;

/** Subscriber to domain notifications. */
@FunctionalInterface
public interface GameEventObserver {
    /** Receives an event synchronously; implementations must not mutate the game or throw. */
    void onGameEvent(GameEvent event);
}
