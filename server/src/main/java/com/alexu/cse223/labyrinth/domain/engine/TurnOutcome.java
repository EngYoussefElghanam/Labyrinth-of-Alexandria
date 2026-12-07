package com.alexu.cse223.labyrinth.domain.engine;

import com.alexu.cse223.labyrinth.domain.events.GameEvent;
import com.alexu.cse223.labyrinth.domain.model.GameState;
import java.util.List;
import java.util.Objects;

/** Immutable result of an attempted move, including the final state and ordered events. */
public record TurnOutcome(Rejection rejection, GameState state, List<GameEvent> events) {
    public enum Rejection {
        NONE,
        OUT_OF_BOUNDS,
        WALL,
        GAME_FINISHED
    }

    public TurnOutcome {
        Objects.requireNonNull(rejection);
        Objects.requireNonNull(state);
        events = List.copyOf(events);
    }

    /** Whether the attempt consumed a turn. */
    public boolean accepted() {
        return rejection == Rejection.NONE;
    }
}
