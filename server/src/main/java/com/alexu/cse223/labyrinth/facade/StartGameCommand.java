package com.alexu.cse223.labyrinth.facade;

/** Validated request to create a game; null seed asks the server to choose one. */
/** Settings used to create a game.
 * @param mazeId id of the maze to load
 * @param levelId difficulty id for enemy movement
 * @param playerName name shown for the player
 * @param seed optional seed for repeatable random choices
 */
public record StartGameCommand(String mazeId, String levelId, String playerName, Long seed) {}
