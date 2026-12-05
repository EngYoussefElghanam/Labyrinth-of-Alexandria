
package com.alexu.cse223.labyrinth.domain.strategy;

import com.alexu.cse223.labyrinth.domain.model.Enemy;
import com.alexu.cse223.labyrinth.domain.model.GameSession;
import com.alexu.cse223.labyrinth.domain.model.Maze;
import com.alexu.cse223.labyrinth.domain.model.Position;
import com.alexu.cse223.labyrinth.domain.random.RandomSource;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Hard level: the enemy follows the shortest path to the hero using BFS.
 */
public final class ShortestPathChaseStrategy implements EnemyMovementStrategy {

    @Override
    public Position nextPosition(Enemy e, GameSession s, RandomSource rng) {
        EnemyMovementUtils.MovementContext context = EnemyMovementUtils.getContext(e, s);
        return firstStepTowards(context.enemyPosition(), context.heroPosition(), context.maze());
    }

    private static Position firstStepTowards(Position start, Position goal, Maze maze) {
        if (start.equals(goal)) {
            return start;
        }

        boolean[][] visited = new boolean[maze.getHeight()][maze.getWidth()];
        Position[][] parent = new Position[maze.getHeight()][maze.getWidth()];
        Deque<Position> queue = new ArrayDeque<>();

        visited[start.getY()][start.getX()] = true;
        queue.add(start);

        while (!queue.isEmpty()) {
            Position current = queue.poll();

            if (current.equals(goal)) {
                return backtrackFirstStep(parent, start, goal);
            }

            for (Position neighbor : EnemyMovementUtils.getNeighbors(current, maze)) {
                if (!visited[neighbor.getY()][neighbor.getX()]) {
                    visited[neighbor.getY()][neighbor.getX()] = true;
                    parent[neighbor.getY()][neighbor.getX()] = current;
                    queue.add(neighbor);
                }
            }
        }

        return start;
    }

    private static Position backtrackFirstStep(Position[][] parent, Position start, Position goal) {
        Position step = goal;

        while (!parent[step.getY()][step.getX()].equals(start)) {
            step = parent[step.getY()][step.getX()];
        }

        return step;
    }
}
