package com.alexu.cse223.labyrinth.domain.model;

import lombok.Getter;

/** A collectible gem placed on a maze cell. */
@Getter
public class Gem {
    private final Position position;

    /** Places the gem at a position.
     * @param position cell containing the gem
     * @throws IllegalArgumentException if the position is null
     */
    public Gem(Position position) {
        if (position == null) throw new IllegalArgumentException("Position of Gem must not be null");
        this.position = position;
    }
}
