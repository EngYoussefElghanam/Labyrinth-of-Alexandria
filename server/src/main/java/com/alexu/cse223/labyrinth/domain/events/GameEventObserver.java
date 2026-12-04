package com.alexu.cse223.labyrinth.domain.events;

public interface GameEventObserver {
    void onGameEvent(GameEvent event);
}
