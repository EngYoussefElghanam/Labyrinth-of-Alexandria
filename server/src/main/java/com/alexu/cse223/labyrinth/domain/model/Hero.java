package com.alexu.cse223.labyrinth.domain.model;

import lombok.Getter;

/** Player character state, including lives and the number of collected gems. */
@Getter
public class Hero {
    /** Current grid location. */
    private Position position;
    /** Current lives, from zero through the fixed maximum. */
    private int lives;
    /** Total gems collected during the game. */
    private int gemsCollected;
    /** Maximum life count, fixed at five. */
    private final int maxNumOfLives;

    /**
     * Creates a hero with a valid starting position and between one and five lives.
     *
     * @param position starting grid location
     * @param startingLives initial lives
     * @throws IllegalArgumentException if the position is null or lives are outside 1–5
     */
    public Hero(Position position, int startingLives) {
        if (position == null || startingLives <= 0 || startingLives > 5) {
            throw new IllegalArgumentException("Invalid Data of Hero");
        }

        this.position = position;
        this.lives = startingLives;
        this.maxNumOfLives = 5; // Starting lives and the game-wide life cap are distinct.
        this.gemsCollected = 0;
    }

    /**
     * Places the hero at a new non-null grid location.
     *
     * @param newPosition destination position
     * @throws IllegalArgumentException if the destination is null
     */
    public void moveTo(Position newPosition) {
        if (newPosition == null) throw new IllegalArgumentException("Position must not  equal null");

        this.position = newPosition;
    }

    /** Adds one life unless the five-life cap has already been reached. */
    public void gainLives() {
        if (this.lives < maxNumOfLives) this.lives++;
    }

    /** Removes one life when at least one life remains. */
    public void loseLives() {
        if (this.lives > 0) this.lives--;
    }

    /**
     * Adds a positive number of collected gems to the score.
     *
     * @param numOfGems positive number of gems collected
     * @throws IllegalArgumentException if the count is not positive
     */
    public void gainGems(int numOfGems) {
        if (numOfGems <= 0) throw new IllegalArgumentException();

        this.gemsCollected += numOfGems;
    }
}
