package com.alexu.cse223.labyrinth.domain.events;

import com.alexu.cse223.labyrinth.domain.model.Position;

/** A gem placed on a free floor cell. */
/**
 * Event published when a new gem appears on the board.
 *
 * @param position cell containing the new gem
 */
public record GemSpawned(Position position) implements GameEvent {}
