package com.alexu.cse223.labyrinth.domain.strategy;
import java.util.ArrayList;
import java.util.List;
import com.alexu.cse223.labyrinth.domain.Position;
import com.alexu.cse223.labyrinth.domain.Direction;


public class EnemyMovementUtils {
    public static List<Position> getNeighbors(Position position) {
        List<Position> neighbors = new ArrayList<>();

        for (Direction direction : Direction.values()) {
            neighbors.add(position.translate(direction));
        }

        return neighbors;
    }
}
