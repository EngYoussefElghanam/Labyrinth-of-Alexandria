package com.alexu.cse223.labyrinth.repository;

import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import com.alexu.cse223.labyrinth.domain.model.GameSession;
import com.alexu.cse223.labyrinth.domain.model.Maze;

public class GameRegistry {
    private static final GameRegistry INSTANCE = new GameRegistry();

    private final ConcurrentHashMap<UUID, GameSession> sessions = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, Maze> mazes = new ConcurrentHashMap<>();

    private GameRegistry() {
    }

    public static GameRegistry getInstance() {
        return INSTANCE;
    }

    public Map<UUID, GameSession> getSessions() {
        return sessions;
    }

    public Map<String, Maze> getMazes() {
        return mazes;
    }

    public void registerMaze(String mazeId, Maze maze) {
        if (mazeId == null || mazeId.isBlank())
            throw new IllegalArgumentException("mazeId must not be null or blank");

        Objects.requireNonNull(maze, "maze must not be null");
        mazes.put(mazeId, maze);
    }

    public Maze getMaze(String mazeId) {
        if (mazeId == null || mazeId.isBlank())
            throw new IllegalArgumentException("mazeId must not be null or blank");

        return mazes.get(mazeId);
    }
}
