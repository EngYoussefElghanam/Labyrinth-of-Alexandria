package com.alexu.cse223.labyrinth.domain.model;

import java.util.Objects;
import lombok.*;

/** Immutable, zero-based maze coordinate; x is the column and y is the row. */
@Getter
public class Position {
    /** Row index, increasing downward. */
    private final int y;
    /** Column index, increasing to the right. */
    private final int x;

    /**
     * Creates a coordinate after rejecting negative row or column values.
     *
     * @param y zero-based row index
     * @param x zero-based column index
     * @throws IllegalArgumentException if either coordinate is negative
     */
    public Position(int y, int x) {
        if (x < 0 || y < 0) throw new IllegalArgumentException("Position coordinates must not be negative");
        this.x = x;
        this.y = y;
    }

    /**
     * Compares coordinates by row and column.
     *
     * @param otherPosition object to compare with this coordinate
     * @return true when both coordinates have the same x and y values
     */
    @Override
    public boolean equals(Object otherPosition) {
        if (this == otherPosition) return true;
        if (!(otherPosition instanceof Position other)) return false;
        return (other.x == this.x) && (other.y == this.y);
    }

    /**
     * Produces a hash consistent with coordinate equality.
     *
     * @return hash code derived from x and y
     */
    @Override
    public int hashCode() {
        return Objects.hash(this.x, this.y);
    }

    /**
     * Returns the adjacent coordinate in the requested cardinal direction.
     *
     * @param directionMove direction to apply to this coordinate
     * @return new coordinate one cell away
     * @throws IllegalArgumentException if the direction is null or translation crosses the zero boundary
     */
    public Position translate(Direction directionMove) {
        if (directionMove == null) throw new IllegalArgumentException("direction move must not be null");
        return switch (directionMove) {
            case UP -> new Position(y - 1, x);
            case DOWN -> new Position(y + 1, x);
            case LEFT -> new Position(y, x - 1);
            case RIGHT -> new Position(y, x + 1);
        };
    }
}
