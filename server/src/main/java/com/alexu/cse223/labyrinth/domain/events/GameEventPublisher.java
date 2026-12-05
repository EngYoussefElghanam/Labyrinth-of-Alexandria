package com.alexu.cse223.labyrinth.domain.events;

public interface GameEventPublisher {
    void subscribe(GameEventObserver observer);

    void publish(GameEvent event);
}
