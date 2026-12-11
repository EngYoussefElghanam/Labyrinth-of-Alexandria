package com.alexu.cse223.labyrinth.domain.model;

import lombok.*;

/** One positioned tile in a maze grid. */
@Getter
public class Cell {
    /** Grid location of this tile, using row as y and column as x. */
    private final Position position;
    /** Rule-bearing kind of tile. */
    private final CellType cellType;

    /**
     * Creates a tile at a non-null position with a non-null type.
     *
     * @param position row and column occupied by the tile
     * @param cellType kind of terrain represented by the tile
     * @throws IllegalArgumentException if either argument is null
     */
    public Cell(Position position, CellType cellType) {
        if (position == null || cellType == null)
            throw new IllegalArgumentException("Position and CellType must not be null");

        this.position = position;
        this.cellType = cellType;
    }

    /**
     * Reports whether a hero may enter this tile; all defined terrain except a wall is walkable.
     *
     * @return true unless this tile is a wall
     */
    public boolean isWalkable() {
        return cellType != null && cellType != CellType.WALL;
    }
}
