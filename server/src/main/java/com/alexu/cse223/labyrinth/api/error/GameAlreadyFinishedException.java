package com.alexu.cse223.labyrinth.api.error;

/** Raised when a move is attempted after a game has ended. */
public class GameAlreadyFinishedException extends RuntimeException {
    /** Creates the error used when a completed game receives another move. */
    public GameAlreadyFinishedException() {
        super("Game is already finished");
    }
}
