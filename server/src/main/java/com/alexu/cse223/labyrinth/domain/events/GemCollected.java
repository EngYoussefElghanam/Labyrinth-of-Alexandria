package com.alexu.cse223.labyrinth.domain.events;

/** Reports lives and total collected gems after collection. */
public record GemCollected(int remainingLives, int totalGemsCollected)
        implements GameEvent {
}
