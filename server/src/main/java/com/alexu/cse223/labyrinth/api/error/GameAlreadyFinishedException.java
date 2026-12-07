package com.alexu.cse223.labyrinth.api.error;

/** Raised when a move is attempted after a game has ended. */
public class GameAlreadyFinishedException extends RuntimeException {
    public GameAlreadyFinishedException() {
        super("Game is already finished");
    }
}
