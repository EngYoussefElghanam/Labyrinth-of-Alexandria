package com.alexu.cse223.labyrinth.domain.engine;

import com.alexu.cse223.labyrinth.domain.events.GameEvent;
import com.alexu.cse223.labyrinth.domain.model.GameState;
import java.util.List;
import java.util.Objects;

/**
 * Immutable result of an attempted move, including the final state and ordered events.
 *
 * @param rejection reason for rejecting the move, or NONE when accepted
 * @param state state after the attempt
 * @param events ordered events published by an accepted turn
 */
public record TurnOutcome(Rejection rejection, GameState state, List<GameEvent> events) {
    /** Reasons a movement attempt can be rejected. */
    public enum Rejection {
        /** The move was accepted. */
        NONE,
        /** The destination was outside the maze. */
        OUT_OF_BOUNDS,
        /** The destination was a wall. */
        WALL,
        /** The game had already ended. */
        GAME_FINISHED
    }

    /**
     * Copies event data and rejects incomplete outcomes.
     *
     * @throws NullPointerException if rejection or state is null
     */
    public TurnOutcome {
        Objects.requireNonNull(rejection);
        Objects.requireNonNull(state);
        events = List.copyOf(events);
    }

    /**
     * Reports whether the move was accepted and consumed a turn.
     *
     * @return true when rejection is NONE
     */
    public boolean accepted() {
        return rejection == Rejection.NONE;
    }
}
