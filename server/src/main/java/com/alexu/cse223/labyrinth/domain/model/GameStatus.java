package com.alexu.cse223.labyrinth.domain.model;

/** Possible states of a game session. */
public enum GameStatus {
    /** The player can continue moving. */ IN_PROGRESS,
    /** The player reached an exit. */ WON,
    /** The player lost all lives. */ LOST
}
