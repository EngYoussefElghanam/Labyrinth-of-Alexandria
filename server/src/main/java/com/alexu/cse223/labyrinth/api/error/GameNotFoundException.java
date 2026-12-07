package com.alexu.cse223.labyrinth.api.error;

import java.util.UUID;

/** Raised when a game identifier is not present in the repository. */
public class GameNotFoundException extends RuntimeException {
    public GameNotFoundException(UUID id) {
        super("Game not found: " + id);
    }
}
