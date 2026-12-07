package com.alexu.cse223.labyrinth.api.error;

/** Raised for wall and out-of-bounds move attempts. */
public class IllegalMoveException extends RuntimeException {
    public IllegalMoveException(String message) {
        super(message);
    }
}
