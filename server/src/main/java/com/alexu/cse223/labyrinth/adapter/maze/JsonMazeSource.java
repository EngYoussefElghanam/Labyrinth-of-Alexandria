package com.alexu.cse223.labyrinth.adapter.maze;

import com.alexu.cse223.labyrinth.api.dto.MazeSummaryDto;
import com.alexu.cse223.labyrinth.domain.model.Cell;
import com.alexu.cse223.labyrinth.domain.model.CellType;
import com.alexu.cse223.labyrinth.domain.model.Maze;
import com.alexu.cse223.labyrinth.domain.model.Position;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Queue;
import java.util.Set;

/**
 * Loads {@link Maze} instances from JSON files on the classpath and implements
 * {@link MazeSource}.
 */
public class JsonMazeSource implements MazeSource {

    private static final int[][] DIRS = { { 1, 0 }, { -1, 0 }, { 0, 1 }, { 0, -1 } };

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final String basePath;

    /**
     * Creates a {@code JsonMazeSource} using the default {@code /mazes/} classpath
     * directory.
     */
    public JsonMazeSource() {
        this("/mazes/");
    }

    /**
     * Creates a {@code JsonMazeSource} using a custom classpath directory prefix.
     *
     * @param basePath non-null classpath prefix (for example {@code /mazes/})
     */
    public JsonMazeSource(String basePath) {
        this.basePath = Objects.requireNonNull(basePath, "basePath must not be null");
    }

    /** Loads and validates one maze resource.
     * @param mazeId id used to find the maze JSON file
     * @return parsed maze
     * @throws IllegalArgumentException if the id or maze data is invalid
     * @throws IllegalStateException if a resource cannot be read
     */
    @Override
    public Maze load(String mazeId) {
        MazeSupport.validateMazeId(mazeId);

        String resourcePath = normalizeBasePath() + mazeId + ".json";
        try (InputStream input = getClass().getResourceAsStream(resourcePath)) {
            if (input == null) {
                throw new IllegalArgumentException("Maze file not found: " + resourcePath);
            }

            JsonNode root = objectMapper.readTree(input);
            String id = root.path("id").asText(mazeId);
            if (!mazeId.equals(id)) {
                throw new IllegalArgumentException("Maze id must match its resource filename: " + mazeId);
            }

            int width = requiredInteger(root, "width");
            int height = requiredInteger(root, "height");

            JsonNode gridNode = root.path("grid");
            if (!gridNode.isArray() || gridNode.size() != height) {
                throw new IllegalArgumentException("Grid row count must equal maze height");
            }

            Cell[][] cells = new Cell[height][width];
            Position entrance = null;
            List<Position> exits = new ArrayList<>();
            Map<Position, Position> portals = new HashMap<>();

            for (int y = 0; y < height; y++) {
                JsonNode rowNode = gridNode.get(y);
                if (rowNode.isTextual()) {
                    String row = rowNode.asText();
                    if (row.length() != width) {
                        throw new IllegalArgumentException("Grid row " + y + " must contain " + width + " cells");
                    }
                    for (int x = 0; x < width; x++) {
                        Position pos = new Position(y, x);
                        String symbol = String.valueOf(row.charAt(x));
                        Cell cell = mapSymbolToCell(pos, symbol);
                        cells[y][x] = cell;
                        if (cell.getCellType() == CellType.ENTRANCE) {
                            entrance = pos;
                        } else if (cell.getCellType() == CellType.EXIT) {
                            exits.add(pos);
                        }
                    }
                } else if (rowNode.isArray() && rowNode.size() == width) {
                    for (int x = 0; x < width; x++) {
                        JsonNode cellNode = rowNode.get(x);
                        if (!cellNode.isTextual()) {
                            throw new IllegalArgumentException("Grid cells must be strings");
                        }
                        String symbol = cellNode.asText();
                        Position pos = new Position(y, x);
                        Cell cell = mapSymbolToCell(pos, symbol);
                        cells[y][x] = cell;
                        if (cell.getCellType() == CellType.ENTRANCE) {
                            entrance = pos;
                        } else if (cell.getCellType() == CellType.EXIT) {
                            exits.add(pos);
                        }
                    }
                } else {
                    throw new IllegalArgumentException("Grid row " + y + " must contain " + width + " cells");
                }
            }

            JsonNode portalsNode = root.path("portals");
            if (!portalsNode.isMissingNode() && !portalsNode.isNull()) {
                if (!portalsNode.isArray()) {
                    throw new IllegalArgumentException("Portals must be an array when provided");
                }
                for (JsonNode p : portalsNode) {
                    Position from = new Position(requiredInteger(p, "fromY"), requiredInteger(p, "fromX"));
                    Position to = new Position(requiredInteger(p, "toY"), requiredInteger(p, "toX"));
                    if (portals.putIfAbsent(from, to) != null) {
                        throw new IllegalArgumentException("A loophole cannot have multiple portal destinations");
                    }
                }
            }

            Maze maze = new Maze(id, width, height, cells, entrance, exits, portals);
            MazeSupport.validateAllExitsReachable(maze);
            return maze;
        } catch (IllegalArgumentException e) {
            throw e;
        } catch (IllegalStateException e) {
            throw new IllegalArgumentException("Invalid maze in " + resourcePath + ": " + e.getMessage(), e);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to load maze from JSON: " + mazeId, e);
        }
    }

    /** Lists the mazes named in the resource catalogue.
     * @return maze summaries in catalogue order
     * @throws IllegalStateException if the catalogue is missing or invalid
     */
    @Override
    public List<MazeSummaryDto> listAvailable() {
        String catalogPath = normalizeBasePath() + "index.json";
        try (InputStream input = getClass().getResourceAsStream(catalogPath)) {
            if (input == null) {
                throw new IllegalStateException("Maze catalogue not found: " + catalogPath);
            }
            JsonNode root = objectMapper.readTree(input);
            JsonNode ids = root.path("mazes");
            if (!ids.isArray()) {
                throw new IllegalStateException("Maze catalogue must contain a mazes array");
            }
            List<MazeSummaryDto> summaries = new ArrayList<>();
            Set<String> seen = new HashSet<>();
            for (JsonNode idNode : ids) {
                if (!idNode.isTextual() || !seen.add(idNode.asText())) {
                    throw new IllegalStateException("Maze catalogue ids must be unique strings");
                }
                Maze maze = load(idNode.asText());
                summaries.add(new MazeSummaryDto(maze.getId(), maze.getWidth(), maze.getHeight()));
            }
            return List.copyOf(summaries);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to load maze catalogue", e);
        }
    }

    private String normalizeBasePath() {
        return basePath.endsWith("/") ? basePath : basePath + "/";
    }

    private Cell mapSymbolToCell(Position pos, String symbol) {
        CellType type = switch (symbol) {
            case "#", "WALL" -> CellType.WALL;
            case "E", "ENTRANCE" -> CellType.ENTRANCE;
            case "X", "EXIT" -> CellType.EXIT;
            case "W", "WELL" -> CellType.WELL;
            case "P", "L", "LOOPHOLE" -> CellType.LOOPHOLE;
            case ".", "FLOOR" -> CellType.FLOOR;
            default -> throw new IllegalArgumentException("Unknown maze symbol: " + symbol);
        };
        return new Cell(pos, type);
    }

    private int requiredInteger(JsonNode node, String field) {
        JsonNode value = node.path(field);
        if (!value.isIntegralNumber() || !value.canConvertToInt()) {
            throw new IllegalArgumentException("Maze field '" + field + "' must be an integer");
        }
        return value.intValue();
    }

    /**
     * Shared adapter helpers for identifier validation and reachability checks.
     */
    static final class MazeSupport {

        private MazeSupport() {
        }

        static void validateMazeId(String mazeId) {
            if (mazeId == null || mazeId.isBlank() || !mazeId.matches("[A-Za-z0-9_-]+")) {
                throw new IllegalArgumentException("Invalid maze id: " + mazeId);
            }
        }

        /**
         * Verifies that every exit in {@code maze} is reachable from its entrance
         * through walkable cells (including {@code WELL} and {@code LOOPHOLE} cells)
         * and portals.
         */
        static void validateAllExitsReachable(Maze maze) {
            int width = maze.getWidth();
            int height = maze.getHeight();
            Position entrance = maze.getEntrance();

            boolean[][] visited = new boolean[height][width];
            Queue<Position> queue = new ArrayDeque<>();

            visited[entrance.getY()][entrance.getX()] = true;
            queue.add(entrance);

            while (!queue.isEmpty()) {
                Position current = queue.poll();
                for (int[] d : DIRS) {
                    int ny = current.getY() + d[0];
                    int nx = current.getX() + d[1];
                    if (ny >= 0 && ny < height && nx >= 0 && nx < width && !visited[ny][nx]) {
                        Position next = new Position(ny, nx);
                        if (maze.cellAt(next).isWalkable()) {
                            visited[ny][nx] = true;
                            queue.add(next);
                        }
                    }
                }
                Position paired = maze.pairedPortal(current);
                if (paired != null
                        && paired.getY() >= 0 && paired.getY() < height
                        && paired.getX() >= 0 && paired.getX() < width
                        && !visited[paired.getY()][paired.getX()]
                        && maze.cellAt(paired).isWalkable()) {
                    visited[paired.getY()][paired.getX()] = true;
                    queue.add(paired);
                }
            }

            for (Position exit : maze.getExits()) {
                if (!visited[exit.getY()][exit.getX()]) {
                    throw new IllegalArgumentException("Exit at " + exit + " is not reachable from ENTRANCE");
                }
            }
        }
    }
}
