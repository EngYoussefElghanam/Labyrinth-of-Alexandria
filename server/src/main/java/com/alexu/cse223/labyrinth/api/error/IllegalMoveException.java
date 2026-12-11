package com.alexu.cse223.labyrinth.api.error;

/** Raised for wall and out-of-bounds move attempts. */
public class IllegalMoveException extends RuntimeException {
    /** Creates an error that explains why a move was rejected.
     * @param message reason for rejecting the move
     */
    public IllegalMoveException(String message) {
        super(message);
    }
}
