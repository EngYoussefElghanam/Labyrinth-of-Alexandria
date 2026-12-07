package com.alexu.cse223.labyrinth.domain.model;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
// import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

import lombok.Getter;

@Getter
public class GameSession {
    private final UUID id;
    private final String playerName;
    private final Maze maze;
    private final Hero hero;
    private final List<Enemy> enemies;
    private final Set<Gem> gems;
    private final String levelId;
    private final long seed;
    private int turnCount;
    private GameStatus status;
    private final Instant startedAt;
    private Instant endedAt;

    public GameSession(
            String playerName,
            Maze maze,
            Hero hero,
            List<Enemy> enemies,
            Set<Gem> gems,
            String levelId,
            long seed) {
        if (playerName == null || playerName.isBlank())
            throw new IllegalArgumentException("playerName must not be null or blank");

        if (levelId == null || levelId.isBlank())
            throw new IllegalArgumentException("levelId must not be null or blank");

        this.maze = Objects.requireNonNull(maze, "maze must not be null");
        this.hero = Objects.requireNonNull(hero, "hero must not be null");
        Objects.requireNonNull(enemies, "enemies must not be null");
        Objects.requireNonNull(gems, "gems must not be null");

        this.id = UUID.randomUUID();
        this.playerName = playerName;
        this.enemies = new ArrayList<>(enemies);
        this.gems = new HashSet<>(gems);
        this.levelId = levelId;
        this.seed = seed;
        this.turnCount = 0;
        this.status = GameStatus.IN_PROGRESS;
        this.startedAt = Instant.now();
    }

    public void increaseTurn() {
        if (this.getStatus() == GameStatus.IN_PROGRESS)
            this.turnCount++;
    }

    /** Marks a running game terminal and freezes its elapsed time. */
    public void finish(GameStatus result) {
        if (result != GameStatus.WON && result != GameStatus.LOST)
            throw new IllegalArgumentException("Expected terminal status");
        if (status != GameStatus.IN_PROGRESS)
            throw new IllegalStateException("Game already finished");
        status = result;
        endedAt = Instant.now();
    }

    public GameState snapshot() {
        List<Position> enemyPositions = enemies.stream()
                .map(Enemy::getPosition)
                .toList();

        List<Position> gemPositions = gems.stream()
                .map(Gem::getPosition)
                .sorted(java.util.Comparator.comparingInt(Position::getY).thenComparingInt(Position::getX))
                .toList();

        Duration elapsed = Duration.between(startedAt, endedAt == null ? Instant.now() : endedAt);

        return new GameState(
                id,
                maze.getId(),
                status,
                hero.getPosition(),
                hero.getLives(),
                turnCount,
                hero.getGemsCollected(),
                enemyPositions,
                gemPositions,
                elapsed);
    }

}
