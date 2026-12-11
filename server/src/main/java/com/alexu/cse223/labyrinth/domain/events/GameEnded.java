package com.alexu.cse223.labyrinth.domain.events;

import com.alexu.cse223.labyrinth.domain.model.GameStatus;

/** Reports the terminal outcome of the game. */
/**
 * Event published when a game reaches a terminal state.
 *
 * @param status terminal status, either WON or LOST
 */
public record GameEnded(GameStatus status) implements GameEvent {}
