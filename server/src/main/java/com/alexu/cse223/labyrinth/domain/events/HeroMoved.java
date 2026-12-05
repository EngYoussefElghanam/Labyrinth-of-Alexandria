package com.alexu.cse223.labyrinth.domain.events;

import com.alexu.cse223.labyrinth.domain.model.Position;

public record HeroMoved(Position from, Position to) implements GameEvent {
}