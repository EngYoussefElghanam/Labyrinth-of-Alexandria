package com.alexu.cse223.labyrinth.domain.strategy;

import java.util.List;

import com.alexu.cse223.labyrinth.domain.Position;
import com.alexu.cse223.labyrinth.domain.model.Enemy;
import com.alexu.cse223.labyrinth.domain.model.GameSession;
import com.alexu.cse223.labyrinth.domain.model.Maze;
import com.alexu.cse223.labyrinth.domain.random.RandomSource;

public class RandomWalkStrategy implements EnemyMovementStrategy {

    @Override
    public Position nextPosition(Enemy e, GameSession s, RandomSource rng) {


        Position currentPosition = e.getPosition();
        Maze maze = s.getMaze();

        List<Position> neighbors =
            EnemyMovementUtils.getLegalNeighbors(currentPosition, maze);

        if (neighbors.isEmpty()) {
            return currentPosition;
        }

        int index = rng.nextInt(neighbors.size());

        return neighbors.get(index);
    }
}
