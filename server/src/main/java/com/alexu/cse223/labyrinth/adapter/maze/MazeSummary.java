package com.alexu.cse223.labyrinth.adapter.maze;

/** Provisional facade catalogue contract; Students 1 and 3 must agree on mapping. */
/** Id and dimensions of a maze.
 * @param id maze catalogue id
 * @param width number of columns
 * @param height number of rows
 */
public record MazeSummary(String id, int width, int height) {}
