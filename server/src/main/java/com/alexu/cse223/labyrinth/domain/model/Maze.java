package com.alexu.cse223.labyrinth.domain.model;

import java.util.ArrayList;
import java.util.ArrayDeque;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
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

    public Maze(
            String id,
            int width,
            int height,
            Cell[][] cells,
            Position entrance,
            List<Position> exits,
            Map<Position, Position> portals) {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("Maze id must not be null or blank");

        if (width < 8 || width > 40 || height < 8 || height > 40)
            throw new IllegalArgumentException("Maze width and height are not valid");

        if (cells == null) throw new IllegalArgumentException("Maze cells must not be null");

        if (entrance == null) throw new IllegalArgumentException("Maze entrance must not be null");

        if (exits == null || exits.isEmpty())
            throw new IllegalArgumentException("Maze exits must not be null or empty");

        this.id = id;
        this.width = width;
        this.height = height;
        // final does not protect data of cells , it just protect the reference of cells
        this.cells = copyCells(cells, width, height);
        this.entrance = entrance;
        this.exits = Collections.unmodifiableList(new ArrayList<>(exits));
        this.portals = portals == null ? Collections.emptyMap() : Collections.unmodifiableMap(new HashMap<>(portals));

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
        if (!isWithinBounds(entrance)) throw new IllegalStateException("Entrance is out of maze bounds");
        int entranceCount = 0;
        Set<Position> gridExits = new HashSet<>();
        Set<Position> loopholes = new HashSet<>();
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                Cell cell = cells[y][x];
                Position expected = new Position(y, x);
                if (!expected.equals(cell.getPosition()))
                    throw new IllegalStateException("Cell position does not match grid at (" + y + ", " + x + ")");
                switch (cell.getCellType()) {
                    case ENTRANCE -> entranceCount++;
                    case EXIT -> gridExits.add(expected);
                    case LOOPHOLE -> loopholes.add(expected);
                    default -> { }
                }
            }
        }
        if (entranceCount != 1 || cellAt(entrance).getCellType() != CellType.ENTRANCE)
            throw new IllegalStateException("Maze must contain exactly one entrance matching the entrance position");
        if (gridExits.isEmpty()) throw new IllegalStateException("Maze must contain at least one exit");
        if (gridExits.size() != exits.size() || !gridExits.equals(new HashSet<>(exits)))
            throw new IllegalStateException("Exit positions must match the exit cells in the grid");

        for (Position exitPos : exits) {
            if (exitPos == null) throw new IllegalStateException("Exit position must not be null");

            if (!isWithinBounds(exitPos)) throw new IllegalStateException("Exit is out of maze bounds");

            if (cellAt(exitPos).getCellType() != CellType.EXIT) throw new IllegalStateException("Exit position must be an exit cell");
        }

        if (!loopholes.equals(portals.keySet()))
            throw new IllegalStateException("Every loophole must have exactly one portal mapping");
        for (Map.Entry<Position, Position> entry : portals.entrySet()) {
            Position from = entry.getKey();
            Position to = entry.getValue();
            if (from == null || to == null) throw new IllegalStateException("Portal positions must not be null");

            if (!isWithinBounds(from) || !isWithinBounds(to))
                throw new IllegalStateException("Portal position is out of maze bounds");

            if (from.equals(to) || cellAt(from).getCellType() != CellType.LOOPHOLE
                    || cellAt(to).getCellType() != CellType.LOOPHOLE)
                throw new IllegalStateException("Portal endpoints must be distinct loophole cells");
            if (!from.equals(portals.get(to)))
                throw new IllegalStateException("Loopholes must be paired bidirectionally");
        }
        if (!isReachableExitPresent()) throw new IllegalStateException("At least one exit must be reachable from the entrance");
    }

    private boolean isReachableExitPresent() {
        Set<Position> visited = new HashSet<>();
        ArrayDeque<Position> pending = new ArrayDeque<>();
        pending.add(entrance);
        visited.add(entrance);
        while (!pending.isEmpty()) {
            Position current = pending.removeFirst();
            if (cellAt(current).getCellType() == CellType.EXIT) return true;
            for (Direction direction : Direction.values()) {
                int nextY = current.getY() + switch (direction) {
                    case UP -> -1;
                    case DOWN -> 1;
                    case LEFT, RIGHT -> 0;
                };
                int nextX = current.getX() + switch (direction) {
                    case LEFT -> -1;
                    case RIGHT -> 1;
                    case UP, DOWN -> 0;
                };
                if (nextY >= 0 && nextY < height && nextX >= 0 && nextX < width) {
                    Position next = new Position(nextY, nextX);
                    if (cellAt(next).isWalkable() && visited.add(next)) pending.addLast(next);
                }
            }
            Position portal = portals.get(current);
            if (portal != null && visited.add(portal)) pending.addLast(portal);
        }
        return false;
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
        if (source.length != height) throw new IllegalArgumentException("Cells height does not match maze height");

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
