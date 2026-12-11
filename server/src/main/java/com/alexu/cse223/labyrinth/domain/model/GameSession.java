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

/** Mutable state for one independently seeded playthrough. */
@Getter
public class GameSession {
    /** Unique identifier assigned when this session is created. */
    private final UUID id;
    /** Name displayed for the player. */
    private final String playerName;
    /** Validated maze used by this game. */
    private final Maze maze;
    /** Player state updated by accepted turns. */
    private final Hero hero;
    /** Enemies currently active in the maze. */
    private final List<Enemy> enemies;
    /** Gems currently available for collection. */
    private final Set<Gem> gems;
    /** Selected movement difficulty identifier. */
    private final String levelId;
    /** Seed used to reproduce this session's random decisions. */
    private final long seed;
    /** Number of accepted turns completed. */
    private int turnCount;
    /** Current lifecycle state. */
    private GameStatus status;
    /** Time at which play began. */
    private final Instant startedAt;
    /** Time at which play ended, or null while the game is active. */
    private Instant endedAt;

    /**
     * Creates a session with defensive copies of its enemy and gem collections.
     *
     * @param playerName nonblank player display name
     * @param maze validated maze for the session
     * @param hero player state positioned in the maze
     * @param enemies initial active enemies
     * @param gems initial collectible gems
     * @param levelId nonblank movement difficulty identifier
     * @param seed random seed retained for reproducible play
     * @throws IllegalArgumentException if the player name or level is null or blank
     * @throws NullPointerException if the maze, hero, enemies, or gems are null
     */
    public GameSession(
            String playerName, Maze maze, Hero hero, List<Enemy> enemies, Set<Gem> gems, String levelId, long seed) {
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

    /** Increments the turn counter only while the game is active. */
    public void increaseTurn() {
        if (this.getStatus() == GameStatus.IN_PROGRESS) this.turnCount++;
    }

    /**
     * Marks a running game as won or lost and records its end time.
     *
     * @param result terminal status to assign
     * @throws IllegalArgumentException if result is not WON or LOST
     * @throws IllegalStateException if this game has already ended
     */
    public void finish(GameStatus result) {
        if (result != GameStatus.WON && result != GameStatus.LOST)
            throw new IllegalArgumentException("Expected terminal status");
        if (status != GameStatus.IN_PROGRESS) throw new IllegalStateException("Game already finished");
        status = result;
        endedAt = Instant.now();
    }

    /**
     * Creates an immutable read model with sorted gem positions and elapsed play time.
     *
     * @return snapshot of current game state
     */
    public GameState snapshot() {
        List<Position> enemyPositions = enemies.stream().map(Enemy::getPosition).toList();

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
