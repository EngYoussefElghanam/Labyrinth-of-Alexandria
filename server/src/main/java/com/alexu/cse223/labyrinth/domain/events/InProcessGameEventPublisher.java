package com.alexu.cse223.labyrinth.domain.events;

import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;

/** Synchronous, registration-ordered Observer publisher; use one per session. */
public class InProcessGameEventPublisher implements GameEventPublisher {
    /** Creates a publisher with no subscribers. */
    public InProcessGameEventPublisher() {}

    private final CopyOnWriteArrayList<GameEventObserver> observers = new CopyOnWriteArrayList<>();

    /**
     * Adds an observer once; duplicate subscriptions are ignored.
     *
     * @param observer non-null event recipient
     * @throws NullPointerException if observer is null
     */
    @Override
    public void subscribe(GameEventObserver observer) {
        observers.addIfAbsent(Objects.requireNonNull(observer));
    }

    /**
     * Removes an observer when it no longer needs updates.
     *
     * @param observer recipient to remove; removing an absent observer has no effect
     */
    public void unsubscribe(GameEventObserver observer) {
        observers.remove(observer);
    }

    /**
     * Notifies registered observers synchronously in registration order. Observers must not throw
     * or reenter the engine.
     *
     * @param event non-null domain notification
     * @throws NullPointerException if event is null
     */
    @Override
    public void publish(GameEvent event) {
        Objects.requireNonNull(event);
        for (GameEventObserver observer : observers) observer.onGameEvent(event);
    }
}
