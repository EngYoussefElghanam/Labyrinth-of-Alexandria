package com.alexu.cse223.labyrinth.domain.creation;

import com.alexu.cse223.labyrinth.domain.model.*;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/** Builds a game session from maze, player, and difficulty settings. */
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

    /** Creates a builder that uses the given enemy factory.
     * @param enemyFactory factory used to create enemies
     * @throws NullPointerException if the factory is null
     */
    public GameSessionBuilder(EnemyFactory enemyFactory) {
        this.enemyFactory = Objects.requireNonNull(enemyFactory, "enemyFactory must not be null");
    }

    /** Sets the maze used by the new session.
     * @param maze maze to use
     * @return this builder
     */
    public GameSessionBuilder withMaze(Maze maze) {
        this.maze = maze;
        return this;
    }

    /** Sets the random seed used for the session.
     * @param seed seed value
     * @return this builder
     */
    public GameSessionBuilder withSeed(long seed) {
        this.seed = seed;
        return this;
    }

    /** Sets the difficulty id used for enemy movement.
     * @param levelId difficulty id
     * @return this builder
     */
    public GameSessionBuilder withLevel(String levelId) {
        this.levelId = levelId;
        return this;
    }

    /** Sets the name shown for the player.
     * @param playerName player name
     * @return this builder
     */
    public GameSessionBuilder withPlayerName(String playerName) {
        this.playerName = playerName;
        return this;
    }

    /** Sets the starting and maximum lives for the hero.
     * @param maxLives number of lives
     * @return this builder
     */
    public GameSessionBuilder withMaxLives(int maxLives) {
        this.maxLives = maxLives;
        return this;
    }

    /** Sets the initial enemy positions.
     * @param enemyPositions positions to use; null means no enemies
     * @return this builder
     */
    public GameSessionBuilder withEnemyPositions(List<Position> enemyPositions) {
        this.enemyPositions = enemyPositions == null ? new ArrayList<>() : new ArrayList<>(enemyPositions);
        return this;
    }

    /** Sets the gems placed in the new session.
     * @param gems gems to use; null means no gems
     * @return this builder
     */
    public GameSessionBuilder withGems(Set<Gem> gems) {
        this.gems = gems == null ? new HashSet<>() : new HashSet<>(gems);
        return this;
    }

    /** Creates a session from the values set on this builder.
     * @return new game session
     * @throws NullPointerException if no maze was set
     * @throws IllegalArgumentException if required settings are invalid
     */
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

        return new GameSession(playerName, maze, hero, enemies, gems, levelId, seed);
    }
}
