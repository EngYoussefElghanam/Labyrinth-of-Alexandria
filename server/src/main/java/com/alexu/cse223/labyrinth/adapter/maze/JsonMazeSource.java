package com.alexu.cse223.labyrinth.adapter.maze;

import com.alexu.cse223.labyrinth.api.dto.MazeSummaryDto;
import com.alexu.cse223.labyrinth.domain.model.*;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashSet;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class JsonMazeSource implements MazeSource {
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final String basePath;

    public JsonMazeSource() {
        this("/mazes/");
    }

    public JsonMazeSource(String basePath) {
        this.basePath = Objects.requireNonNull(basePath, "basePath must not be null");
    }

    @Override
    public Maze load(String mazeId) {
        if (mazeId == null || mazeId.isBlank()) throw new IllegalArgumentException("mazeId must not be null or blank");
        if (!mazeId.matches("[A-Za-z0-9_-]+")) throw new IllegalArgumentException("Invalid maze id: " + mazeId);

        String resourcePath = basePath + mazeId + ".json";
        try (InputStream input = getClass().getResourceAsStream(resourcePath)) {
            if (input == null) throw new IllegalArgumentException("Maze file not found: " + resourcePath);

            JsonNode root = objectMapper.readTree(input);
            String id = root.path("id").asText(mazeId);
            if (!mazeId.equals(id)) throw new IllegalArgumentException("Maze id must match its resource filename: " + mazeId);
            int width = requiredInteger(root, "width");
            int height = requiredInteger(root, "height");
            if (width < 8 || width > 40 || height < 8 || height > 40)
                throw new IllegalArgumentException("Maze width and height must each be between 8 and 40");
            JsonNode gridNode = root.path("grid");
            if (!gridNode.isArray() || gridNode.size() != height)
                throw new IllegalArgumentException("Grid row count must equal maze height");
            Cell[][] cells = new Cell[height][width];
            Position entrance = null;
            List<Position> exits = new ArrayList<>();
            Map<Position, Position> portals = new HashMap<>();

            for (int y = 0; y < height; y++) {
                JsonNode rowNode = gridNode.get(y);
                if (rowNode.isTextual()) {
                    String row = rowNode.asText();
                    if (row.length() != width)
                        throw new IllegalArgumentException("Grid row " + y + " must contain exactly " + width + " cells");
                    for (int x = 0; x < width; x++) {
                        Position pos = new Position(y, x);
                        String symbol = String.valueOf(row.charAt(x));
                        cells[y][x] = mapSymbolToCell(pos, symbol);
                        if ("E".equals(symbol)) entrance = pos;
                        else if ("X".equals(symbol)) exits.add(pos);
                    }
                    continue;
                }
                if (!rowNode.isArray() || rowNode.size() != width)
                    throw new IllegalArgumentException("Grid row " + y + " must contain exactly " + width + " cells");
                for (int x = 0; x < width; x++) {
                    JsonNode cellNode = rowNode.get(x);
                    if (!cellNode.isTextual()) throw new IllegalArgumentException("Grid cells must be strings");
                    String symbol = cellNode.asText();
                    Position pos = new Position(y, x);
                    cells[y][x] = mapSymbolToCell(pos, symbol);

                    if ("E".equals(symbol) || "ENTRANCE".equalsIgnoreCase(symbol)) entrance = pos;
                    else if ("X".equals(symbol) || "EXIT".equalsIgnoreCase(symbol)) exits.add(pos);
                }
            }

            JsonNode portalsNode = root.path("portals");
            if (!portalsNode.isMissingNode() && !portalsNode.isArray())
                throw new IllegalArgumentException("Portals must be an array when provided");
            if (portalsNode.isArray()) {
                for (JsonNode p : portalsNode) {
                    Position from = new Position(requiredInteger(p, "fromY"), requiredInteger(p, "fromX"));
                    Position to = new Position(requiredInteger(p, "toY"), requiredInteger(p, "toX"));
                    if (portals.putIfAbsent(from, to) != null)
                        throw new IllegalArgumentException("A loophole cannot have multiple portal destinations");
                }
            }

            return new Maze(id, width, height, cells, entrance, exits, portals);
        } catch (IllegalArgumentException e) {
            throw e;
        } catch (IllegalStateException e) {
            throw new IllegalArgumentException("Invalid maze data in " + resourcePath + ": " + e.getMessage(), e);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to load maze from JSON: " + mazeId, e);
        }
    }

    @Override
    public List<MazeSummaryDto> listAvailable() {
        String catalogPath = basePath + "index.json";
        try (InputStream input = getClass().getResourceAsStream(catalogPath)) {
            if (input == null) throw new IllegalStateException("Maze catalogue not found: " + catalogPath);
            JsonNode root = objectMapper.readTree(input);
            JsonNode ids = root.path("mazes");
            if (!ids.isArray()) throw new IllegalStateException("Maze catalogue must contain a mazes array");
            List<MazeSummaryDto> summaries = new ArrayList<>();
            HashSet<String> seen = new HashSet<>();
            for (JsonNode idNode : ids) {
                if (!idNode.isTextual() || !seen.add(idNode.asText()))
                    throw new IllegalStateException("Maze catalogue ids must be unique strings");
                Maze maze = load(idNode.asText());
                summaries.add(new MazeSummaryDto(maze.getId(), maze.getWidth(), maze.getHeight()));
            }
            return List.copyOf(summaries);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to load maze catalogue", e);
        }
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
        if (!value.isIntegralNumber() || !value.canConvertToInt())
            throw new IllegalArgumentException("Maze field '" + field + "' must be an integer");
        return value.intValue();
    }
}
