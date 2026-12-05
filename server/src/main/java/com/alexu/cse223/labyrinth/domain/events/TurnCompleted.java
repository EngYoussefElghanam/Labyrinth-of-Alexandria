package com.alexu.cse223.labyrinth.domain.events;

public record TurnCompleted(int turnNumber) implements GameEvent {

}