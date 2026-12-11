package com.alexu.cse223.labyrinth.domain.strategy;

import com.alexu.cse223.labyrinth.domain.model.*;
import com.alexu.cse223.labyrinth.domain.model.Enemy;
import com.alexu.cse223.labyrinth.domain.model.GameSession;
import com.alexu.cse223.labyrinth.domain.model.Maze;
import java.util.ArrayList;
import java.util.List;

/** Finds adjacent cells that enemies can use while moving through a maze. */
public class EnemyMovementUtils {
    /** Creates the movement helper. */
    public EnemyMovementUtils() {}

    /** Returns the four cells next to a position without checking the maze.
     * @param position starting cell
     * @return adjacent positions, which may be outside the maze
     */
    public static List<Position> getNeighbors(Position position) {
        List<Position> neighbors = new ArrayList<>();

        for (Direction direction : Direction.values()) {
            neighbors.add(position.translate(direction));
        }

        return neighbors;
    }

    /** Returns adjacent cells inside the maze that enemies can enter.
     * @param position starting cell
     * @param maze maze that limits movement
     * @return in-bounds cells other than walls, wells, and portals
     */
    public static List<Position> getNeighbors(Position position, Maze maze) {
        List<Position> neighbors = new ArrayList<>();
        for (Direction direction : Direction.values()) {
            Position candidate;
            try {
                candidate = position.translate(direction);
            } catch (IllegalArgumentException outside) {
                continue;
            }
            if (candidate.getX() >= maze.getWidth() || candidate.getY() >= maze.getHeight()) continue;
            CellType type = maze.cellAt(candidate).getCellType();
            if (type != CellType.WALL && type != CellType.WELL && type != CellType.LOOPHOLE) neighbors.add(candidate);
        }
        return neighbors;
    }

    /** Returns legal adjacent cells not occupied by another enemy.
     * @param moving enemy choosing a destination
     * @param session current game state
     * @return legal unoccupied neighboring cells
     */
    public static List<Position> getLegalNeighbors(Enemy moving, GameSession session) {
        List<Position> neighbors = getNeighbors(moving.getPosition(), session.getMaze());
        neighbors.removeIf(candidate -> session.getEnemies().stream()
                .anyMatch(other -> other != moving && candidate.equals(other.getPosition())));
        return neighbors;
    }

    /** Positions and maze used to choose an enemy move.
     * @param enemyPosition current enemy position
     * @param heroPosition current hero position
     * @param maze maze used for movement
     */
    public record MovementContext(Position enemyPosition, Position heroPosition, Maze maze) {}

    /** Builds the current movement context from a game session.
     * @param e enemy that will move
     * @param s session containing the enemy and hero
     * @return their positions and the session maze
     */
    public static MovementContext getContext(Enemy e, GameSession s) {
        return new MovementContext(e.getPosition(), s.getHero().getPosition(), s.getMaze());
    }
}
