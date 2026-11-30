package com.alexu.cse223.labyrinth.domain.model;

import lombok.Getter;

@Getter 
public class Gem {
    private final Position position;

    public Gem(Position position) {
        if (position == null )
            throw new IllegalArgumentException("Position of Gem must not be null");
        this.position = position;
    }
}
