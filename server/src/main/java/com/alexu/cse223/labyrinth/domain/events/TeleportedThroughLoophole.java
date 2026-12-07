package com.alexu.cse223.labyrinth.domain.events;

import com.alexu.cse223.labyrinth.domain.model.Position;

public record TeleportedThroughLoophole(Position from, Position to) implements GameEvent {
}
