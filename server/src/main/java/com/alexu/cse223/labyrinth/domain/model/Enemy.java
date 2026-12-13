package com.alexu.cse223.labyrinth.domain.model;

import lombok.Getter;

/** A uniquely identified guardian with a mutable maze position. */
@Getter
public class Enemy {
    /** Stable identifier used to distinguish this enemy from others. */
    private final String id;
    /** Current grid position. */
    private Position position;

    /**
     * Creates an enemy at the supplied position.
     *
     * @param id non-null identifier for this enemy
     * @param position initial grid location
     * @throws IllegalArgumentException if the identifier or position is null
     */
    public Enemy(String id, Position position) {
        if (id == null || position == null) throw new IllegalArgumentException("Position and id must not be null");

        this.id = id;
        this.position = position;
    }

    /**
     * Updates this enemy's position after its movement strategy has selected a destination.
     *
     * @param newPosition destination assigned to the enemy
     * @throws IllegalArgumentException if this enemy's current position is null
     */
    public void moveTo(Position newPosition) {
        if (position == null) throw new IllegalArgumentException("Position must not be null");

        this.position = newPosition;
    }
}
