package com.alexu.cse223.labyrinth.domain.strategy;

import com.alexu.cse223.labyrinth.domain.model.Enemy;
import com.alexu.cse223.labyrinth.domain.model.GameSession;
import com.alexu.cse223.labyrinth.domain.model.Position;
import com.alexu.cse223.labyrinth.domain.random.RandomSource;
import java.util.List;

/** Easy level: the enemy moves randomly to a legal neighbouring cell. */
public final class RandomWalkStrategy implements EnemyMovementStrategy {
    /** Creates a strategy that chooses a random legal neighboring cell. */
    public RandomWalkStrategy() {}


    /**
     * Chooses a uniformly indexed legal adjacent cell, or stays in place when none is available.
     *
     * @param e enemy whose movement is being selected
     * @param s current session and maze
     * @param rng source used to choose among legal neighboring cells
     * @return selected neighboring cell, or the enemy's current cell when trapped
     */
    @Override
    public Position nextPosition(Enemy e, GameSession s, RandomSource rng) {
        EnemyMovementUtils.MovementContext context = EnemyMovementUtils.getContext(e, s);
        Position enemyPosition = context.enemyPosition();
        List<Position> neighbors = EnemyMovementUtils.getLegalNeighbors(e, s);
        if (neighbors.isEmpty()) {
            return enemyPosition;
        }

        int index = rng.chooseIndex(neighbors.size());
        return neighbors.get(index);
    }
}
