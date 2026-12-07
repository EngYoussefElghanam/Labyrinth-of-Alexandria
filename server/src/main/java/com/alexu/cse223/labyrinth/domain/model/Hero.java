package com.alexu.cse223.labyrinth.domain.model;

import lombok.Getter;

@Getter
public class Hero {
    private Position position;
    private int lives;
    private int gemsCollected;
    private final int maxNumOfLives;

    /** Creates a hero with the supplied starting lives and the fixed five-life cap. */
    public Hero(Position position, int startingLives) {
        if (position == null || startingLives <= 0 || startingLives > 5) {
            throw new IllegalArgumentException("Invalid Data of Hero");
        }

        this.position = position;
        this.lives = startingLives;
        this.maxNumOfLives = 5; // Starting lives and the game-wide life cap are distinct.
        this.gemsCollected = 0;
    }

    public void moveTo(Position newPosition) {
        if (newPosition == null)
            throw new IllegalArgumentException("Position must not  equal null");

        this.position = newPosition;
    }

    public void gainLives() {
        if (this.lives < maxNumOfLives)
            this.lives++;
    }

    public void loseLives() {
        if (this.lives > 0)
            this.lives--;
    }

    public void gainGems(int numOfGems) {
        if (numOfGems <= 0)
            throw new IllegalArgumentException();

        this.gemsCollected += numOfGems;
    }

}
