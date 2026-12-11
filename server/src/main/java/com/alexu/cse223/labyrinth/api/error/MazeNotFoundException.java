package com.alexu.cse223.labyrinth.api.error;

/** Raised when the requested maze identifier is not in the catalogue. */
public class MazeNotFoundException extends RuntimeException {
    /** Creates an error for a maze id that has no resource.
     * @param mazeId id that was not found
     */
    public MazeNotFoundException(String mazeId) {
        super("Maze not found: " + mazeId);
    }
}
