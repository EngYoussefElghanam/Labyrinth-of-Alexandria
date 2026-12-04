package com.alexu.cse223.labyrinth.domain.events;

import java.util.ArrayList;
import java.util.List;

public class InProcessGameEventPublisher implements GameEventPublisher {
    private final List<GameEventObserver> observers = new ArrayList<>();

    @Override
    public void subscribe(GameEventObserver observer) {
        observers.add(observer);
    }

    @Override
    public void publish(GameEvent event) {
        for (GameEventObserver observer : observers) {
            observer.onGameEvent(event);
        }
    }
}
