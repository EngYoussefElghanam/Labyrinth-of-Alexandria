package com.alexu.cse223.labyrinth.api.error;

/** Raised when a maze identifier is unknown or its data is invalid. */
public class InvalidMazeException extends RuntimeException {
    /** Creates an error for invalid maze data.
     * @param message validation failure details
     */
    public InvalidMazeException(String message) {
        super(message);
    }
}
