package com.alexu.cse223.labyrinth.domain.events;

import com.alexu.cse223.labyrinth.domain.model.GameStatus;

/** Reports the terminal outcome of the game. */
public record GameEnded(GameStatus status) implements GameEvent {
}
