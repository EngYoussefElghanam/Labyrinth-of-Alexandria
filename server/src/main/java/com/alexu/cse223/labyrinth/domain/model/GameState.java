package com.alexu.cse223.labyrinth.domain.model;

import java.time.Duration;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

import lombok.Getter;

@Getter
public class GameState {
    private final UUID gameId;
    private final String mazeId;
    private final GameStatus status;
    private final Position heroPosition;
    private final int lives;
    private final int turnCount;
    private final int gemsCollected;
    private final List<Position> enemies;
    private final List<Position> gems;
    private final Duration elapsed;

    public GameState(
            UUID gameId,
            String mazeId,
            GameStatus status,
            Position heroPosition,
            int lives,
            int turnCount,
            int gemsCollected,
            List<Position> enemies,
            List<Position> gems,
            Duration elapsed) {

        this.gameId = Objects.requireNonNull(gameId, "gameId must not be null");
        if (mazeId == null || mazeId.isBlank())
            throw new IllegalArgumentException("mazeId must not be null or blank");

        this.mazeId = mazeId;
        this.status = Objects.requireNonNull(status, "status must not be null");
        this.heroPosition = Objects.requireNonNull(heroPosition, "heroPosition must not be null");

        if (lives < 0)
            throw new IllegalArgumentException("lives must not be negative");

        if (turnCount < 0)
            throw new IllegalArgumentException("turnCount must not be negative");

        if (gemsCollected < 0)
            throw new IllegalArgumentException("gemsCollected must not be negative");

        Objects.requireNonNull(enemies, "enemies must not be null");
        Objects.requireNonNull(gems, "gems must not be null");
        this.elapsed = Objects.requireNonNull(elapsed, "elapsed must not be null");

        this.lives = lives;
        this.turnCount = turnCount;
        this.gemsCollected = gemsCollected;
        this.enemies = List.copyOf(enemies);
        this.gems = List.copyOf(gems);
    }
}
