package com.alexu.cse223.labyrinth.adapter.maze;

import com.alexu.cse223.labyrinth.adapter.maze.JsonMazeSource.MazeSupport;
import com.alexu.cse223.labyrinth.domain.model.Cell;
import com.alexu.cse223.labyrinth.domain.model.CellType;
import com.alexu.cse223.labyrinth.domain.model.Maze;
import com.alexu.cse223.labyrinth.domain.model.Position;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Adapter that adapts legacy text-based maze representations into {@link Maze}
 * and implements {@link MazeSource}.
 */
public class LegacyTextMazeAdapter implements MazeSource {

    private final String basePath;

    /**
     * Creates a {@code LegacyTextMazeAdapter} reading {@code .txt} mazes from
     * {@code /mazes/}.
     */
    public LegacyTextMazeAdapter() {
        this("/mazes/");
    }

    /**
     * Creates a {@code LegacyTextMazeAdapter} reading {@code .txt} mazes from a
     * custom classpath prefix.
     *
     * @param basePath non-null classpath directory prefix
     */
    public LegacyTextMazeAdapter(String basePath) {
        this.basePath = Objects.requireNonNull(basePath, "basePath must not be null");
    }

    /**
     * Loads and validates a legacy text maze from the configured classpath directory.
     *
     * @param mazeId non-blank identifier used to locate the text resource
     * @return validated maze parsed from the resource
     * @throws IllegalArgumentException if the identifier is invalid or the resource is missing
     * @throws IllegalStateException if the resource cannot be read
     */
    @Override
    public Maze load(String mazeId) {
        MazeSupport.validateMazeId(mazeId);
        String prefix = basePath.endsWith("/") ? basePath : basePath + "/";
        String resourcePath = prefix + mazeId + ".txt";

        try (InputStream input = getClass().getResourceAsStream(resourcePath)) {
            if (input == null) {
                throw new IllegalArgumentException("Legacy maze file not found: " + resourcePath);
            }
            List<String> lines = new ArrayList<>();
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(input, StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    if (!line.isBlank()) {
                        lines.add(line);
                    }
                }
            }
            return adapt(mazeId, lines);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to read legacy maze: " + mazeId, e);
        }
    }

    /**
     * Reports that legacy text resources do not provide a browsable maze catalogue.
     *
     * @return never returns because this adapter does not support catalogue listing
     * @throws UnsupportedOperationException always because text resources cannot be enumerated
     */
    @Override
    public List<MazeSummary> listAvailable() {
        throw new UnsupportedOperationException("Catalogue listing is not supported for legacy text mazes");
    }

    /**
     * Adapts a list of equal-length text lines into a validated {@link Maze}.
     *
     * @param mazeId valid non-blank maze identifier
     * @param lines  non-null, non-empty list of equal-length maze rows
     * @return constructed and validated {@link Maze} instance
     * @throws IllegalArgumentException if {@code mazeId} or {@code lines} are
     *                                  invalid,
     *                                  a character is unrecognized, or the maze
     *                                  violates rules
     */
    public Maze adapt(String mazeId, List<String> lines) {
        MazeSupport.validateMazeId(mazeId);
        Objects.requireNonNull(lines, "lines must not be null");
        if (lines.isEmpty()) {
            throw new IllegalArgumentException("lines must not be empty");
        }

        int height = lines.size();
        int width = lines.get(0).length();
        Cell[][] cells = new Cell[height][width];
        Position entrance = null;
        List<Position> exits = new ArrayList<>();
        Map<Position, Position> portals = new HashMap<>();

        for (int y = 0; y < height; y++) {
            String row = Objects.requireNonNull(lines.get(y), "row must not be null");
            if (row.length() != width) {
                throw new IllegalArgumentException("All rows must have equal width at row " + y);
            }

            for (int x = 0; x < width; x++) {
                char ch = row.charAt(x);
                Position pos = new Position(y, x);
                Cell cell = mapCharToCell(pos, ch);
                cells[y][x] = cell;

                if (cell.getCellType() == CellType.ENTRANCE) {
                    entrance = pos;
                } else if (cell.getCellType() == CellType.EXIT) {
                    exits.add(pos);
                }
            }
        }

        Maze maze = new Maze(mazeId, width, height, cells, entrance, exits, portals);
        MazeSupport.validateAllExitsReachable(maze);
        return maze;
    }

    private Cell mapCharToCell(Position pos, char ch) {
        CellType type = switch (ch) {
            case '#' -> CellType.WALL;
            case 'E' -> CellType.ENTRANCE;
            case 'X' -> CellType.EXIT;
            case 'W' -> CellType.WELL;
            case 'P', 'L' -> CellType.LOOPHOLE;
            case '.' -> CellType.FLOOR;
            default -> throw new IllegalArgumentException("Unsupported legacy maze character: '" + ch + "'");
        };
        return new Cell(pos, type);
    }
}
