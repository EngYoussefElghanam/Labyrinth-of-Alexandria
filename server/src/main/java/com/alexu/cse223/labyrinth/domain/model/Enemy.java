package com.alexu.cse223.labyrinth.domain.model;

import lombok.Getter;

@Getter

public class Enemy {
    private final String id;
    private Position position;

    public Enemy(String id, Position position) {
        if (id == null || position == null)
            throw new IllegalArgumentException("Position and id must not be null");

        this.id = id;
        this.position = position;
    }
    
    public void moveTo(Position newPosition) {
        if (position == null)
            throw new IllegalArgumentException("Position must not be null");

        this.position = newPosition;
    }
}
