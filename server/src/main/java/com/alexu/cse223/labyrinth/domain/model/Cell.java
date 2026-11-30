package com.alexu.cse223.labyrinth.domain.model;

import lombok.*;

@Getter
public class Cell {
    private final Position position;
    private final CellType cellType;

    public Cell(Position position, CellType cellType) {
        if (position == null || cellType == null)
            throw new IllegalArgumentException("Position and CellType must not be null");
        
        this.position = position;
        this.cellType = cellType;
    }

    public boolean isWalkable() {
        return cellType != null && cellType != CellType.WALL;
    }
}
