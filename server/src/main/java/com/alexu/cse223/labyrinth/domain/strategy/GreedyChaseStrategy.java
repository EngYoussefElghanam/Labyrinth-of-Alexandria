package com.alexu.cse223.labyrinth.domain.strategy;


import com.alexu.cse223.labyrinth.domain.model.*;
import com.alexu.cse223.labyrinth.domain.random.RandomSource;

import java.util.List;

public class GreedyChaseStrategy implements EnemyMovementStrategy {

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

        for(Position neighbor: neighbors){
            int distance = Math.abs(neighbor.x - heroPosition.x)
                + Math.abs(neighbor.y - heroPosition.y);
            if(minDistance > distance){
                minDistance = distance;

                bestPosition = neighbor;
            }
        }

        return bestPosition;


    }
}
