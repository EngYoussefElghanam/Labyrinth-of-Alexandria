package com.alexu.cse223.labyrinth.domain.model;

import lombok.Getter;

@Getter 
public class Hero {
    private Position position;
    private int lives;
    private int gemsCollected;
    private int maxNumOfLives;
    
    public Hero(Position position, int maxNumOfLives) {
        if (position == null || maxNumOfLives <= 0 || maxNumOfLives > 5) {
            throw new IllegalArgumentException("Invalid Data of Hero");
        }

        this.position = position;
        this.lives = maxNumOfLives;
        this.maxNumOfLives = maxNumOfLives;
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
