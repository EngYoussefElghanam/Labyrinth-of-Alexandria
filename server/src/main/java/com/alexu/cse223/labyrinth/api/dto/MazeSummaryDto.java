package com.alexu.cse223.labyrinth.api.dto;

/** Maze catalogue item returned by GET /api/mazes. */
public record MazeSummaryDto(String id, int width, int height) {}
