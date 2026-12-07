package com.alexu.cse223.labyrinth.facade;

/** Provisional start command; Student 3 must finalize defaults and validation. */
public record StartGameCommand(String mazeId, String levelId, String playerName, long seed) {}
