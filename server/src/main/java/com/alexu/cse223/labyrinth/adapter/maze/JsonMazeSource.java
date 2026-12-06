package com.alexu.cse223.labyrinth.adapter.maze;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import com.alexu.cse223.labyrinth.api.dto.MazeSummaryDto;
import com.alexu.cse223.labyrinth.domain.model.*;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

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
        if (mazeId == null || mazeId.isBlank())
            throw new IllegalArgumentException("mazeId must not be null or blank");

        String resourcePath = basePath + mazeId + ".json";
        try (InputStream input = getClass().getResourceAsStream(resourcePath)) {
            if (input == null)
                throw new IllegalArgumentException("Maze file not found: " + resourcePath);

            JsonNode root = objectMapper.readTree(input);
            String id = root.path("id").asText(mazeId);
            int width = root.path("width").asInt();
            int height = root.path("height").asInt();
            Cell[][] cells = new Cell[height][width];
            Position entrance = null;
            List<Position> exits = new ArrayList<>();
            Map<Position, Position> portals = new HashMap<>();

            JsonNode gridNode = root.path("grid");
            for (int y = 0; y < height; y++) {
                JsonNode rowNode = gridNode.path(y);
                for (int x = 0; x < width; x++) {
                    String symbol = rowNode.path(x).asText(".");
                    Position pos = new Position(x, y);
                    cells[y][x] = mapSymbolToCell(pos, symbol);

                    if ("E".equals(symbol) || "ENTRANCE".equalsIgnoreCase(symbol))
                        entrance = pos;
                    else if ("X".equals(symbol) || "EXIT".equalsIgnoreCase(symbol))
                        exits.add(pos);
                }
            }

            JsonNode portalsNode = root.path("portals");
            if (portalsNode.isArray()) {
                for (JsonNode p : portalsNode) {
                    Position from = new Position(p.path("fromY").asInt(), p.path("fromX").asInt());
                    Position to = new Position(p.path("toY").asInt(), p.path("toX").asInt());
                    portals.put(from, to);
                }
            }

            return new Maze(id, width, height, cells, entrance, exits, portals);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to load maze from JSON: " + mazeId, e);
        }
    }

    @Override
    public List<MazeSummaryDto> listAvailable() {
        return List.of();
    }

    private Cell mapSymbolToCell(Position pos, String symbol) {
        CellType type = switch (symbol) {
            case "#", "WALL" -> CellType.WALL;
            case "E", "ENTRANCE" -> CellType.ENTRANCE;
            case "X", "EXIT" -> CellType.EXIT;
            case "W", "WELL" -> CellType.WELL;
            case "P", "L", "LOOPHOLE" -> CellType.LOOPHOLE;
            default -> CellType.FLOOR;
        };
        return new Cell(pos, type);
    }
}
