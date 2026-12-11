package com.alexu.cse223.labyrinth.domain.events;

/** Subscriber to domain notifications emitted after game state changes. */
@FunctionalInterface
public interface GameEventObserver {
    /**
     * Receives one event synchronously; observers should not mutate the game or throw exceptions.
     *
     * @param event immutable domain notification
     */
    void onGameEvent(GameEvent event);
}
