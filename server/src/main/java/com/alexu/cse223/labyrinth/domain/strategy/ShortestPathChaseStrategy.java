package com.alexu.cse223.labyrinth.domain.strategy;

import com.alexu.cse223.labyrinth.domain.model.Maze;
import com.alexu.cse223.labyrinth.domain.model.Position;

import java.util.List;

public class ShortestPathChaseStrategy extends  EnemyMovementStrategy{

    @Override
    public Position nextPosition(Enemy e, GameSession s, RandomSource rng) {
        Position enemyPosition = e.getPosition();
        Position heroPosition = s.getHero().getPosition();
        Maze maze = s.getMaze();
        int minDistance = Integer.MAX_VALUE;
        Position bestPosition = enemyPosition;

        List<Position> neighbors =
            EnemyMovementUtils.getLegalNeighbors(enemyPosition, maze);


        if (neighbors.isEmpty()) {
            return enemyPosition;
        }

        //dijkstra neededddddd
    }
}
