package com.alexu.cse223.labyrinth.domain.strategy;

import com.alexu.cse223.labyrinth.domain.model.*;
import com.alexu.cse223.labyrinth.domain.random.RandomSource;

import java.util.*;

public class ShortestPathChaseStrategy implements EnemyMovementStrategy {

    private record Node(Position position, int distance) {}

    @Override
    public Position nextPosition(Enemy e, GameSession s, RandomSource rng) {

        EnemyMovementUtils.MovementContext context =
            EnemyMovementUtils.getContext(e, s);

        Position enemyPosition = context.enemyPosition();
        Maze maze = context.maze();
        Position heroPosition = context.heroPosition();


        return ucs(enemyPosition, heroPosition, maze);
    }

    private Position ucs(Position start, Position goal, Maze maze) {

        PriorityQueue<Node> pq = new PriorityQueue<>(
            Comparator.comparingInt(Node::distance)
        );

        pq.offer(new Node(start, 0));

        int[][] distance = new int[maze.getHeight()][maze.getWidth()];
        Position[][] parent = new Position[maze.getHeight()][maze.getWidth()];

        for (int[] row : distance) {
            Arrays.fill(row, -1);
        }

        distance[start.getY()][start.getX()] = 0;

        while (!pq.isEmpty()) {

            Node current = pq.poll();

            Position currentPosition = current.position();
            int currentDistance = current.distance();


            if (currentDistance != distance[currentPosition.getY()][currentPosition.getX()]) {
                continue;
            }

            if (currentPosition.equals(goal)) {

                if (start.equals(goal)) {
                    return start;
                }

                Position step = goal;

                while (!parent[step.getY()][step.getX()].equals(start)) {
                    step = parent[step.getY()][step.getX()];
                }

                return step;
            }

            List<Position> neighbors =
                EnemyMovementUtils.getNeighbors(currentPosition, maze);

            for (Position neighbor : neighbors) {

                int newDistance = currentDistance + 1;

                if (distance[neighbor.getY()][neighbor.getX()] == -1 ||
                    newDistance < distance[neighbor.getY()][neighbor.getX()]) {

                    distance[neighbor.getY()][neighbor.getX()] = newDistance;
                    parent[neighbor.getY()][neighbor.getX()] = currentPosition;

                    pq.offer(new Node(neighbor, newDistance));
                }
            }
        }

        return start;
    }
}
