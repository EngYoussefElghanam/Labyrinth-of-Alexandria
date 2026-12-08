package com.alexu.cse223.labyrinth.domain.events;

import com.alexu.cse223.labyrinth.domain.model.Position;

/** A gem placed on a free floor cell. */
public record GemSpawned(Position position) implements GameEvent {}
