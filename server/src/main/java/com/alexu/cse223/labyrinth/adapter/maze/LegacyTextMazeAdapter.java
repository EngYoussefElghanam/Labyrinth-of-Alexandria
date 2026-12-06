package com.alexu.cse223.labyrinth.adapter.maze;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import com.alexu.cse223.labyrinth.domain.model.*;

public class LegacyTextMazeAdapter {

    public Maze adapt(String mazeId, List<String> lines) {
        if (mazeId == null || mazeId.isBlank())
            throw new IllegalArgumentException("mazeId must not be null or blank");

        Objects.requireNonNull(lines, "lines must not be null");
        if (lines.isEmpty())
            throw new IllegalArgumentException("lines must not be empty");

        int height = lines.size();
        int width = lines.get(0).length();
        Cell[][] cells = new Cell[height][width];
        Position entrance = null;
        List<Position> exits = new ArrayList<>();
        Map<Position, Position> portals = new HashMap<>();

        for (int y = 0; y < height; y++) {
            String row = lines.get(y);
            if (row.length() != width) {
                throw new IllegalArgumentException("All rows must have equal width at row " + y);
            }

            for (int x = 0; x < width; x++) {
                char ch = row.charAt(x);
                Position pos = new Position(x, y);
                cells[y][x] = mapCharToCell(pos, ch);

                if (ch == 'E') {
                    entrance = pos;
                } else if (ch == 'X') {
                    exits.add(pos);
                }
            }
        }

        return new Maze(mazeId, width, height, cells, entrance, exits, portals);
    }

    private Cell mapCharToCell(Position pos, char ch) {
        CellType type = switch (ch) {
            case '#' -> CellType.WALL;
            case 'E' -> CellType.ENTRANCE;
            case 'X' -> CellType.EXIT;
            case 'W' -> CellType.WELL;
            case 'P', 'L' -> CellType.LOOPHOLE;
            default -> CellType.FLOOR;
        };
        return new Cell(pos, type);
    }
}
