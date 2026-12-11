package com.alexu.cse223.labyrinth.repository;

import com.alexu.cse223.labyrinth.domain.model.GameSession;
import com.alexu.cse223.labyrinth.domain.model.Maze;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** Stores game sessions and mazes for the running application. */
public class GameRegistry {
    private static final GameRegistry INSTANCE = new GameRegistry();

    private final ConcurrentHashMap<UUID, GameSession> sessions = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, Maze> mazes = new ConcurrentHashMap<>();

    private GameRegistry() {}

    /** Returns the shared registry used by the application.
     * @return singleton registry
     */
    public static GameRegistry getInstance() {
        return INSTANCE;
    }

    /** Returns the map that stores active sessions by game id.
     * @return shared session map
     */
    public Map<UUID, GameSession> getSessions() {
        return sessions;
    }

    /** Returns the map that stores mazes by maze id.
     * @return shared maze map
     */
    public Map<String, Maze> getMazes() {
        return mazes;
    }

    /** Stores a maze under its catalogue id.
     * @param mazeId non-blank maze id
     * @param maze maze to store
     * @throws IllegalArgumentException if the id is blank
     * @throws NullPointerException if the maze is null
     */
    public void registerMaze(String mazeId, Maze maze) {
        if (mazeId == null || mazeId.isBlank()) throw new IllegalArgumentException("mazeId must not be null or blank");

        Objects.requireNonNull(maze, "maze must not be null");
        mazes.put(mazeId, maze);
    }

    /** Finds a maze by id.
     * @param mazeId non-blank maze id
     * @return the maze, or {@code null} if it is not registered
     * @throws IllegalArgumentException if the id is blank
     */
    public Maze getMaze(String mazeId) {
        if (mazeId == null || mazeId.isBlank()) throw new IllegalArgumentException("mazeId must not be null or blank");

        return mazes.get(mazeId);
    }
}
