
package com.alexu.cse223.labyrinth.domain.strategy;

import com.alexu.cse223.labyrinth.domain.model.Enemy;
import com.alexu.cse223.labyrinth.domain.model.GameSession;
import com.alexu.cse223.labyrinth.domain.model.Maze;
import com.alexu.cse223.labyrinth.domain.model.Position;
import com.alexu.cse223.labyrinth.domain.random.RandomSource;

import java.util.List;

/**
 * Easy level: the enemy moves randomly to a legal neighbouring cell.
 */
public final class RandomWalkStrategy implements EnemyMovementStrategy {

    @Override
    public Position nextPosition(Enemy e, GameSession s, RandomSource rng) {
        EnemyMovementUtils.MovementContext context = EnemyMovementUtils.getContext(e, s);
        Position enemyPosition = context.enemyPosition();
        Maze maze = context.maze();

        List<Position> neighbors = EnemyMovementUtils.getNeighbors(enemyPosition, maze);
        if (neighbors.isEmpty()) {
            return enemyPosition;
        }

        int index = rng.chooseIndex(neighbors.size());
        return neighbors.get(index);
    }
}
