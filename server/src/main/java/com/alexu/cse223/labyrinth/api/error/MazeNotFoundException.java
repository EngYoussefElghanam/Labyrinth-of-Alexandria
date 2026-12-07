package com.alexu.cse223.labyrinth.api.error;

/** Raised when the requested maze identifier is not in the catalogue. */
public class MazeNotFoundException extends RuntimeException {
    public MazeNotFoundException(String mazeId) {
        super("Maze not found: " + mazeId);
    }
}
