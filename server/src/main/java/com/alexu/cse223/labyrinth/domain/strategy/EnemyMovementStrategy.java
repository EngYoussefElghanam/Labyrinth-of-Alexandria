package com.alexu.cse223.labyrinth.domain.strategy;

import com.alexu.cse223.labyrinth.domain.model.*;
import com.alexu.cse223.labyrinth.domain.random.RandomSource;

/** Selects a legal neighboring cell for an enemy during a turn. */
public interface EnemyMovementStrategy {
    /**
     * Chooses one adjacent legal cell, or the current cell when no move is possible.
     *
     * @param e enemy whose movement is being selected
     * @param s current game session and maze
     * @param rng per-session random source for choices that need randomness
     * @return chosen legal destination
     */
    Position nextPosition(Enemy e, GameSession s, RandomSource rng);
}
