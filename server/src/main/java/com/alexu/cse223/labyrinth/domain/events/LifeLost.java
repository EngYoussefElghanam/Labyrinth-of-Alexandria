package com.alexu.cse223.labyrinth.domain.events;

/** Reports remaining lives after one life is lost. */
/**
 * Event published after a well or enemy collision removes a life.
 *
 * @param remainingLives life count after the loss
 */
public record LifeLost(int remainingLives) implements GameEvent {}
