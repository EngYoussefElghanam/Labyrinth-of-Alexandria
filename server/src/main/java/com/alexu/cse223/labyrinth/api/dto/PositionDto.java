package com.alexu.cse223.labyrinth.api.dto;

/**
 * API coordinate with zero-based column x and row y.
 *
 * @param x zero-based column
 * @param y zero-based row
 */
public record PositionDto(int x, int y) {}
