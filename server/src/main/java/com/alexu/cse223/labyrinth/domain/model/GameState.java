package com.alexu.cse223.labyrinth.domain.model;

import java.time.Duration;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import lombok.Getter;

/** Immutable snapshot returned to application and presentation layers. */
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

    /**
     * Creates a snapshot and copies both position lists so callers cannot mutate game state.
     *
     * @param gameId unique session identifier
     * @param mazeId maze catalogue identifier
     * @param status current game lifecycle status
     * @param heroPosition hero coordinate
     * @param lives remaining lives
     * @param turnCount accepted turns completed
     * @param gemsCollected total gems collected
     * @param enemies current enemy coordinates
     * @param gems current gem coordinates
     * @param elapsed elapsed play duration
     * @throws IllegalArgumentException if mazeId is blank or any count is negative
     * @throws NullPointerException if a required object or collection is null
     */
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
        if (mazeId == null || mazeId.isBlank()) throw new IllegalArgumentException("mazeId must not be null or blank");

        this.mazeId = mazeId;
        this.status = Objects.requireNonNull(status, "status must not be null");
        this.heroPosition = Objects.requireNonNull(heroPosition, "heroPosition must not be null");

        if (lives < 0) throw new IllegalArgumentException("lives must not be negative");

        if (turnCount < 0) throw new IllegalArgumentException("turnCount must not be negative");

        if (gemsCollected < 0) throw new IllegalArgumentException("gemsCollected must not be negative");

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
