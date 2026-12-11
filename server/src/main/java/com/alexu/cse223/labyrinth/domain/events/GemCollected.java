package com.alexu.cse223.labyrinth.domain.events;

/** Reports lives and total collected gems after collection. */
/**
 * Event published after the hero collects a gem.
 *
 * @param remainingLives lives after collection
 * @param totalGemsCollected cumulative gems collected
 */
public record GemCollected(int remainingLives, int totalGemsCollected) implements GameEvent {}
