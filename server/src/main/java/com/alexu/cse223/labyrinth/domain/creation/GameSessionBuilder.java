package com.alexu.cse223.labyrinth.domain.creation;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

import com.alexu.cse223.labyrinth.domain.model.*;;

public class GameSessionBuilder {
    private static final int DEFAULT_MAX_LIVES = 3;

    private final EnemyFactory enemyFactory;
    private Maze maze;
    private long seed;
    private String levelId;
    private String playerName = "Player";
    private int maxLives = DEFAULT_MAX_LIVES;
    private List<Position> enemyPositions = new ArrayList<>();
    private Set<Gem> gems = new HashSet<>();

    public GameSessionBuilder(EnemyFactory enemyFactory) {
        this.enemyFactory = Objects.requireNonNull(enemyFactory, "enemyFactory must not be null");
    }

    public GameSessionBuilder withMaze(Maze maze) {
        this.maze = maze;
        return this;
    }

    public GameSessionBuilder withSeed(long seed) {
        this.seed = seed;
        return this;
    }

    public GameSessionBuilder withLevel(String levelId) {
        this.levelId = levelId;
        return this;
    }

    public GameSessionBuilder withPlayerName(String playerName) {
        this.playerName = playerName;
        return this;
    }

    public GameSessionBuilder withMaxLives(int maxLives) {
        this.maxLives = maxLives;
        return this;
    }

    public GameSessionBuilder withEnemyPositions(List<Position> enemyPositions) {
        this.enemyPositions = enemyPositions == null
                ? new ArrayList<>()
                : new ArrayList<>(enemyPositions);
        return this;
    }

    public GameSessionBuilder withGems(Set<Gem> gems) {
        this.gems = gems == null
                ? new HashSet<>()
                : new HashSet<>(gems);
        return this;
    }

    public GameSession build() {
        Objects.requireNonNull(maze, "maze must not be null");
        if (levelId == null || levelId.isBlank())
            throw new IllegalArgumentException("levelId must not be null or blank");

        if (playerName == null || playerName.isBlank())
            throw new IllegalArgumentException("playerName must not be null or blank");

        Hero hero = new Hero(maze.getEntrance(), maxLives);

        List<Enemy> enemies = new ArrayList<>();
        for (Position pos : enemyPositions) {
            enemies.add(enemyFactory.create(pos));
        }

        return new GameSession(
                playerName,
                maze,
                hero,
                enemies,
                gems,
                levelId,
                seed);
    }
}

