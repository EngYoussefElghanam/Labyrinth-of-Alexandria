package com.alexu.cse223.labyrinth.domain.strategy;

import com.alexu.cse223.labyrinth.domain.model.*;
import com.alexu.cse223.labyrinth.domain.random.RandomSource;

public interface EnemyMovementStrategy {
    public Position nextPosition(Enemy e, GameSession s, RandomSource rng);
}
