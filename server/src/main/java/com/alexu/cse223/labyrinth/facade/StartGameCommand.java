package com.alexu.cse223.labyrinth.facade;

/** Validated request to create a game; null seed asks the server to choose one. */
public record StartGameCommand(String mazeId, String levelId, String playerName, Long seed) {}
