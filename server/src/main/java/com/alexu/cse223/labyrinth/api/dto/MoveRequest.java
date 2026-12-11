package com.alexu.cse223.labyrinth.api.dto;

/** One cardinal direction attempted by the player. */
/**
 * JSON request for one cardinal movement attempt.
 *
 * @param direction direction name, case-insensitive
 */
public record MoveRequest(String direction) {}
