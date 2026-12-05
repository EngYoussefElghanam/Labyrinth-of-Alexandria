package com.alexu.cse223.labyrinth.domain.events;

public record LifeLost(int remainingLives) implements GameEvent {

}
