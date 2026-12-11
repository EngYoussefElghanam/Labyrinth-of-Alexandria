package com.alexu.cse223.labyrinth.domain.events;

import com.alexu.cse223.labyrinth.domain.model.Position;

/**
 * Event published when the hero changes grid cells.
 *
 * @param from position before movement
 * @param to position after movement
 */
public record HeroMoved(Position from, Position to) implements GameEvent {}
