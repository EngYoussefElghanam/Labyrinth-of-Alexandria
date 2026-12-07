package com.alexu.cse223.labyrinth.domain.events;

import com.alexu.cse223.labyrinth.domain.model.GameState;

/** Last event of an accepted turn, carrying its authoritative snapshot. */
public record TurnCompleted(int turnNumber, GameState state) implements GameEvent {
    /** Compatibility constructor for observers needing only a turn number. */
    public TurnCompleted(int turnNumber) {
        this(turnNumber, null);
    }
}
