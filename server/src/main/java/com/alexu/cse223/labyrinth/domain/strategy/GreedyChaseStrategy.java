package com.alexu.cse223.labyrinth.domain.strategy;

import com.alexu.cse223.labyrinth.domain.model.*;
import com.alexu.cse223.labyrinth.domain.random.RandomSource;
import java.util.List;
import lombok.Getter;

/** Medium enemy strategy. Chases the hero within the sensing radius; otherwise, moves randomly. */
public class GreedyChaseStrategy implements EnemyMovementStrategy {

    public static final int DEFAULT_SENSING_RADIUS = 5;

    @Getter
    private final int sensingRadius;

    private final EnemyMovementStrategy fallback;

    public GreedyChaseStrategy() {
        this(DEFAULT_SENSING_RADIUS);
    }

    /**
     * @param sensingRadius maximum detection distance; must be non-negative
     */
    public GreedyChaseStrategy(int sensingRadius) {
        this(sensingRadius, new RandomWalkStrategy());
    }

    /** Custom fallback constructor, mainly for testing. */
    GreedyChaseStrategy(int sensingRadius, EnemyMovementStrategy fallback) {
        if (sensingRadius < 0) {
            throw new IllegalArgumentException("Sensing radius must be >= 0");
        }
        this.sensingRadius = sensingRadius;
        this.fallback = fallback;
    }

    /** Chases by Manhattan distance inside the radius and otherwise uses the random fallback. */
    @Override
    public Position nextPosition(Enemy e, GameSession s, RandomSource rng) {
        EnemyMovementUtils.MovementContext context = EnemyMovementUtils.getContext(e, s);
        Position enemyPosition = context.enemyPosition();
        Position heroPosition = context.heroPosition();
        Maze maze = context.maze();

        if (manhattan(enemyPosition, heroPosition) > sensingRadius) {
            return fallback.nextPosition(e, s, rng);
        }

        List<Position> neighbors = EnemyMovementUtils.getLegalNeighbors(e, s);
        if (neighbors.isEmpty()) {
            return enemyPosition;
        }

        Position bestPosition = enemyPosition;
        int minDistance = Integer.MAX_VALUE;

        for (Position neighbor : neighbors) {
            int distance = manhattan(neighbor, heroPosition);
            if (distance < minDistance) {
                minDistance = distance;
                bestPosition = neighbor;
            }
        }

        return bestPosition;
    }

    private static int manhattan(Position a, Position b) {
        return Math.abs(a.getX() - b.getX()) + Math.abs(a.getY() - b.getY());
    }
}
