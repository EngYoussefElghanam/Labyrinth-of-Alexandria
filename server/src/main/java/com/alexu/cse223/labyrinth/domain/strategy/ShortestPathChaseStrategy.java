package com.alexu.cse223.labyrinth.domain.strategy;

import com.alexu.cse223.labyrinth.domain.model.Enemy;
import com.alexu.cse223.labyrinth.domain.model.GameSession;
import com.alexu.cse223.labyrinth.domain.model.Maze;
import com.alexu.cse223.labyrinth.domain.model.Position;
import com.alexu.cse223.labyrinth.domain.random.RandomSource;
import java.util.ArrayDeque;
import java.util.Deque;

/** Hard level: the enemy follows the shortest path to the hero using BFS. */
public final class ShortestPathChaseStrategy implements EnemyMovementStrategy {
    /** Creates a strategy that follows a shortest path to the hero. */
    public ShortestPathChaseStrategy() {}


    /**
     * Uses breadth-first search to choose the first step of a shortest legal path to the hero.
     * If no path exists, chooses a legal neighbor at random or stays in place when trapped.
     *
     * @param e enemy whose movement is being selected
     * @param s current session and maze
     * @param rng source used if the hero cannot be reached
     * @return selected next cell
     */
    @Override
    public Position nextPosition(Enemy e, GameSession s, RandomSource rng) {
        EnemyMovementUtils.MovementContext context = EnemyMovementUtils.getContext(e, s);
        Position step = firstStepTowards(e, s, context.enemyPosition(), context.heroPosition(), context.maze());
        if (step != null) return step;
        var legal = EnemyMovementUtils.getLegalNeighbors(e, s);
        return legal.isEmpty() ? context.enemyPosition() : legal.get(rng.chooseIndex(legal.size()));
    }

    private static Position firstStepTowards(
            Enemy enemy, GameSession session, Position start, Position goal, Maze maze) {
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
                if (session.getEnemies().stream()
                        .anyMatch(other -> other != enemy && neighbor.equals(other.getPosition()))) continue;
                if (!visited[neighbor.getY()][neighbor.getX()]) {
                    visited[neighbor.getY()][neighbor.getX()] = true;
                    parent[neighbor.getY()][neighbor.getX()] = current;
                    queue.add(neighbor);
                }
            }
        }

        return null;
    }

    private static Position backtrackFirstStep(Position[][] parent, Position start, Position goal) {
        Position step = goal;

        while (!parent[step.getY()][step.getX()].equals(start)) {
            step = parent[step.getY()][step.getX()];
        }

        return step;
    }
}
