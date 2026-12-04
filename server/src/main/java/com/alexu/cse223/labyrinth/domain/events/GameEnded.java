package com.alexu.cse223.labyrinth.domain.events;

import com.alexu.cse223.labyrinth.domain.model.GameStatus;

public record GameEnded(GameStatus status) implements GameEvent {
}