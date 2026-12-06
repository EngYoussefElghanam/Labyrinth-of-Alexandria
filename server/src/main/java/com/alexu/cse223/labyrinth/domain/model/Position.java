package com.alexu.cse223.labyrinth.domain.model;

import java.util.Objects;
import lombok.*;

@Getter

public class Position {
    private final int y;
    private final int x;

    public Position(int x, int y) {
        if (x < 0 || y < 0)
            throw new IllegalArgumentException("Position coordinates must not be negative");
        this.x = x;
        this.y = y;
    }

    @Override
    public boolean equals(Object otherPosition) {
        if (this == otherPosition)
            return true;
        if (!(otherPosition instanceof Position other))
            return false;
        return (other.x == this.x) && (other.y == this.y);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.x, this.y);
    }

    public Position translate(Direction directionMove) {
        if (directionMove == null)
            throw new IllegalArgumentException("direction move must not be null");
        return switch (directionMove) {
            case UP -> new Position(x - 1, y);
            case DOWN -> new Position(x + 1, y);
            case LEFT -> new Position(x, y - 1);
            case RIGHT -> new Position(x, y + 1);
        };
    }

}
