package com.alexu.cse223.labyrinth.api.dto;

/** Maze catalogue item returned by GET /api/mazes. */
/**
 * Compact maze catalogue item.
 *
 * @param id maze identifier
 * @param width number of columns
 * @param height number of rows
 */
public record MazeSummaryDto(String id, int width, int height) {}
