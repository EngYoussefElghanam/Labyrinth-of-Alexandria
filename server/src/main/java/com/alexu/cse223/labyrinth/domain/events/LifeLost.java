package com.alexu.cse223.labyrinth.domain.events;

/** Reports remaining lives after one life is lost. */
public record LifeLost(int remainingLives) implements GameEvent {

}
