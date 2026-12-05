package com.alexu.cse223.labyrinth.domain.strategy;
import java.util.ArrayList;
import java.util.List;
import com.alexu.cse223.labyrinth.domain.model.*;
import com.alexu.cse223.labyrinth.domain.model.Enemy;
import com.alexu.cse223.labyrinth.domain.model.GameSession;
import com.alexu.cse223.labyrinth.domain.model.Maze;

// I have changed the modifier of class from private to public
public class EnemyMovementUtils {
    public static List<Position> getNeighbors(Position position) {
        List<Position> neighbors = new ArrayList<>();

        for (Direction direction : Direction.values()) {
            neighbors.add(position.translate(direction));
        }

        return neighbors;
    }
    public record MovementContext(
        Position enemyPosition,
        Position heroPosition,
        Maze maze
    ) {}

    public static MovementContext getContext(Enemy e, GameSession s) {
        return new MovementContext(
            e.getPosition(),
            s.getHero().getPosition(),
            s.getMaze()
        );
    }
}
