package com.alexu.cse223.labyrinth.domain.events;

public record GemCollected(int remainingLives, int totalGemsCollected)
        implements GameEvent {
}
