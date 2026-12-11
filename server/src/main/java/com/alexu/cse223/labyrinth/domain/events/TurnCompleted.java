package com.alexu.cse223.labyrinth.domain.events;

import com.alexu.cse223.labyrinth.domain.model.GameState;

/**
 * Last event of an accepted turn, carrying its authoritative snapshot.
 *
 * @param turnNumber completed turn count
 * @param state immutable state snapshot after this turn
 */
public record TurnCompleted(int turnNumber, GameState state) implements GameEvent {
    /**
     * Creates a turn notification without an attached state snapshot.
     *
     * @param turnNumber completed turn count
     */
    public TurnCompleted(int turnNumber) {
        this(turnNumber, null);
    }
}
