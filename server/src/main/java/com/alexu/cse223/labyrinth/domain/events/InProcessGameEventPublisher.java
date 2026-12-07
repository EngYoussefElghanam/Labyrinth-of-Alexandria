package com.alexu.cse223.labyrinth.domain.events;

import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;

/** Synchronous, registration-ordered Observer publisher; use one per session. */
public class InProcessGameEventPublisher implements GameEventPublisher {
    private final CopyOnWriteArrayList<GameEventObserver> observers = new CopyOnWriteArrayList<>();

    /** Registers an observer once. */
    @Override
    public void subscribe(GameEventObserver observer) {
        observers.addIfAbsent(Objects.requireNonNull(observer));
    }

    /** Removes an observer when it no longer needs updates. */
    public void unsubscribe(GameEventObserver observer) {
        observers.remove(observer);
    }

    /**
     * Notifies registered observers synchronously. Observers must not throw or reenter the engine.
     */
    @Override
    public void publish(GameEvent event) {
        Objects.requireNonNull(event);
        for (GameEventObserver observer : observers) observer.onGameEvent(event);
    }
}
