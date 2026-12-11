package com.alexu.cse223.labyrinth.domain.events;

import com.alexu.cse223.labyrinth.domain.model.Position;

/**
 * Event published when the hero is transported between paired loopholes.
 *
 * @param from portal entered by the hero
 * @param to paired destination portal
 */
public record TeleportedThroughLoophole(Position from, Position to) implements GameEvent {}
