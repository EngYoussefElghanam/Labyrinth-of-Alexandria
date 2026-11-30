package com.alexu.cse223.labyrinth.domain.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import lombok.Getter;

public class Maze {
    @Getter
    private final String id;
    @Getter
    private final int width;
    @Getter
    private final int height;
    private final Cell[][] cells;
    @Getter
    private final Position entrance;
    @Getter
    private final List<Position> exits;
    @Getter
    private final Map<Position, Position> portals;

    public Maze(String id, int width, int height, Cell[][] cells, Position entrance, List<Position> exits,
            Map<Position, Position> portals) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Maze id must not be null or blank");
        }
        if (width < 8 || width > 40 || height < 8 || height > 40) {
            throw new IllegalArgumentException("Maze width and height are not valid");
        }
        if (cells == null) {
            throw new IllegalArgumentException("Maze cells must not be null");
        }
        if (entrance == null) {
            throw new IllegalArgumentException("Maze entrance must not be null");
        }
        if (exits == null || exits.isEmpty()) {
            throw new IllegalArgumentException("Maze exits must not be null or empty");
        }

        this.id = id;
        this.width = width;
        this.height = height;
        // final does not protect data of cells , it just protect the reference of cells
        this.cells = copyCells(cells, width, height);
        this.entrance = entrance;
        this.exits = Collections.unmodifiableList(new ArrayList<>(exits));
        this.portals = portals == null
                ? Collections.emptyMap()
                : Collections.unmodifiableMap(new HashMap<>(portals));

        validate();
    }

    public Cell[][] getCells() {
        return copyCells(this.cells, this.width, this.height);
    }

    public Cell cellAt(Position position) {
        if (position == null) {
            throw new IllegalArgumentException("Position must not be null");
        }
        if (!isWithinBounds(position)) {
            throw new IndexOutOfBoundsException(
                    "Position (" + position.getX() + ", " + position.getY() + ") is out of maze bounds");
        }
        return cells[position.getY()][position.getX()];
    }

    public void validate() {
        if (!isWithinBounds(entrance))
            throw new IllegalStateException("Entrance is out of maze bounds");

        Cell entranceCell = cellAt(entrance);
        if (!entranceCell.isWalkable())
            throw new IllegalStateException("Entrance cell must be walkable");

        for (Position exitPos : exits) {
            if (exitPos == null)
                throw new IllegalStateException("Exit position must not be null");

            if (!isWithinBounds(exitPos))
                throw new IllegalStateException("Exit is out of maze bounds");

            if (!cellAt(exitPos).isWalkable())
                throw new IllegalStateException("Exit cell must be walkable");
        }

        for (Map.Entry<Position, Position> entry : portals.entrySet()) {
            Position from = entry.getKey();
            Position to = entry.getValue();
            if (from == null || to == null)
                throw new IllegalStateException("Portal positions must not be null");

            if (!isWithinBounds(from) || !isWithinBounds(to))
                throw new IllegalStateException("Portal position is out of maze bounds");

            if (!cellAt(from).isWalkable() || !cellAt(to).isWalkable())
                throw new IllegalStateException("Portal cells must be walkable");
        }

    }

    public Position pairedPortal(Position p) {
        if (p == null) {
            return null;
        }
        return portals.get(p);
    }

    private boolean isWithinBounds(Position p) {
        return p.getX() >= 0 && p.getX() < width && p.getY() >= 0 && p.getY() < height;
    }

    private static Cell[][] copyCells(Cell[][] source, int width, int height) {
        if (source.length != height)
            throw new IllegalArgumentException("Cells height does not match maze height");

        Cell[][] copy = new Cell[height][width];
        for (int y = 0; y < height; y++) {
            if (source[y] == null || source[y].length != width)
                throw new IllegalArgumentException("Cells width does not match maze width at row " + y);

            for (int x = 0; x < width; x++) {
                if (source[y][x] == null)
                    throw new IllegalArgumentException("Cell at (" + x + ", " + y + ") must not be null");

                copy[y][x] = source[y][x];
            }
        }
        return copy;
    }
}
