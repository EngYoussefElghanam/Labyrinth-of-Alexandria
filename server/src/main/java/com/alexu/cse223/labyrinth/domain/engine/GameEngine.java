package com.alexu.cse223.labyrinth.domain.engine;

import com.alexu.cse223.labyrinth.domain.events.*;
import com.alexu.cse223.labyrinth.domain.model.*;
import com.alexu.cse223.labyrinth.domain.random.RandomSource;
import com.alexu.cse223.labyrinth.domain.random.SeededRandomSource;
import com.alexu.cse223.labyrinth.domain.strategy.EnemyMovementStrategy;
import com.alexu.cse223.labyrinth.domain.strategy.EnemyMovementUtils;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/** Executes turns for exactly one game. Keep one instance per session, including its RNG. */
public final class GameEngine {
    private final GameSession session;
    private final EnemyMovementStrategy strategy;
    private final RandomSource random;
    private final GameEventPublisher publisher;
    private final GemSpawner spawner;
    private final double probability;
    private final int gemLimit;

    /** Creates an engine with a persistent RNG initialized from the session seed.
     * @param session game whose turns this engine runs
     * @param strategy enemy movement strategy
     * @param publisher sends events after accepted turns
     * @param probability chance of spawning a gem on an eligible turn, from 0 to 1
     * @param gemLimit maximum number of gems on the maze
     * @throws NullPointerException if a required collaborator is null
     * @throws IllegalArgumentException if the probability or limit is invalid
     */
    public GameEngine(
            GameSession session,
            EnemyMovementStrategy strategy,
            GameEventPublisher publisher,
            double probability,
            int gemLimit) {
        this(session, strategy, new SeededRandomSource(session.getSeed()), publisher, probability, gemLimit);
    }

    /** Creates an engine with explicitly supplied random, event, and movement collaborators.
     * @param session game whose turns this engine runs
     * @param strategy enemy movement strategy
     * @param random random source used by enemies and gem placement
     * @param publisher sends events after accepted turns
     * @param probability chance of spawning a gem on an eligible turn, from 0 to 1
     * @param gemLimit maximum number of gems on the maze
     * @throws NullPointerException if a required collaborator is null
     * @throws IllegalArgumentException if the probability or limit is invalid
     */
    public GameEngine(
            GameSession session,
            EnemyMovementStrategy strategy,
            RandomSource random,
            GameEventPublisher publisher,
            double probability,
            int gemLimit) {
        this.session = Objects.requireNonNull(session);
        this.strategy = Objects.requireNonNull(strategy);
        this.random = Objects.requireNonNull(random);
        this.publisher = Objects.requireNonNull(publisher);
        if (!Double.isFinite(probability) || probability < 0 || probability > 1 || gemLimit < 0)
            throw new IllegalArgumentException("Invalid gem probability or limit");
        this.probability = probability;
        this.gemLimit = gemLimit;
        this.spawner = new GemSpawner(random);
    }

    /** Executes one move and publishes events if it is accepted.
     * A rejected move does not advance the turn or publish events.
     * @param direction cardinal direction to try
     * @return rejection reason, resulting state, and ordered events
     * @throws NullPointerException if the direction is null
     */
    public synchronized TurnOutcome playTurn(Direction direction) {
        Objects.requireNonNull(direction, "direction");
        if (session.getStatus() != GameStatus.IN_PROGRESS) return reject(TurnOutcome.Rejection.GAME_FINISHED);
        Hero hero = session.getHero();
        Maze maze = session.getMaze();
        Position from = hero.getPosition();
        Position target;
        try {
            target = from.translate(direction);
        } catch (IllegalArgumentException outside) {
            return reject(TurnOutcome.Rejection.OUT_OF_BOUNDS);
        }
        if (!inBounds(target)) return reject(TurnOutcome.Rejection.OUT_OF_BOUNDS);
        if (!maze.cellAt(target).isWalkable()) return reject(TurnOutcome.Rejection.WALL);

        List<GameEvent> events = new ArrayList<>();
        session.increaseTurn();
        hero.moveTo(target);
        events.add(new HeroMoved(from, target));
        Collision collision = new Collision();
        boolean lostLife = applyCellEffects(events, collision);
        if (running()) {
            moveEnemies();
            // At most one life is lost per accepted turn, including respawn collisions.
            if (!lostLife && enemyAt(hero.getPosition())) {
                defeatEnemyAt(hero.getPosition(), collision);
                loseLife(events);
            }
        }
        // Replacement is installed only after all surviving enemies have moved.
        respawnDefeatedEnemy(collision, events);
        if (running()) spawnGem(events);
        GameState state = session.snapshot();
        events.add(new TurnCompleted(state.getTurnCount(), state));
        TurnOutcome outcome = new TurnOutcome(TurnOutcome.Rejection.NONE, state, events);
        for (GameEvent event : events) publisher.publish(event);
        return outcome;
    }

    private TurnOutcome reject(TurnOutcome.Rejection reason) {
        return new TurnOutcome(reason, session.snapshot(), List.of());
    }

    private boolean running() {
        return session.getStatus() == GameStatus.IN_PROGRESS;
    }

    private boolean inBounds(Position p) {
        return p != null
                && p.getX() >= 0
                && p.getY() >= 0
                && p.getX() < session.getMaze().getWidth()
                && p.getY() < session.getMaze().getHeight();
    }

    private boolean enemyAt(Position p) {
        return session.getEnemies().stream().anyMatch(e -> e.getPosition().equals(p));
    }

    private boolean applyCellEffects(List<GameEvent> events, Collision collision) {
        Hero hero = session.getHero();
        Maze maze = session.getMaze();
        Position p = hero.getPosition();
        if (maze.cellAt(p).getCellType() == CellType.WELL || enemyAt(p)) {
            if (enemyAt(p)) defeatEnemyAt(p, collision);
            loseLife(events);
            return true;
        }
        if (maze.cellAt(p).getCellType() == CellType.LOOPHOLE) {
            Position paired = maze.pairedPortal(p);
            if (paired != null) {
                hero.moveTo(paired);
                events.add(new TeleportedThroughLoophole(p, paired));
                p = paired;
            }
        }
        if (maze.cellAt(p).getCellType() == CellType.WELL || enemyAt(p)) {
            if (enemyAt(p)) defeatEnemyAt(p, collision);
            loseLife(events);
            return true;
        }
        final Position landing = p;
        if (session.getGems().removeIf(g -> g.getPosition().equals(landing))) {
            hero.gainLives();
            hero.gainGems(1);
            events.add(new GemCollected(hero.getLives(), hero.getGemsCollected()));
        }
        if (maze.getExits().contains(p)) finish(GameStatus.WON, events);
        return false;
    }

    private void loseLife(List<GameEvent> events) {
        Hero hero = session.getHero();
        hero.loseLives();
        events.add(new LifeLost(hero.getLives()));
        if (hero.getLives() == 0) {
            // The final death ends the session at the collision cell.
            finish(GameStatus.LOST, events);
        } else {
            hero.moveTo(session.getMaze().getEntrance());
        }
    }

    /** A turn can contain at most one life loss and therefore one defeated enemy. */
    private static final class Collision {
        private Enemy enemy;
        private int index;
        private Position position;
    }

    private void defeatEnemyAt(Position position, Collision collision) {
        List<Enemy> enemies = session.getEnemies();
        for (int i = 0; i < enemies.size(); i++) {
            if (enemies.get(i).getPosition().equals(position)) {
                collision.index = i;
                collision.enemy = enemies.remove(i);
                collision.position = position;
                return;
            }
        }
    }

    private void respawnDefeatedEnemy(Collision collision, List<GameEvent> events) {
        if (collision.enemy == null) return;
        Position spawn = running() ? chooseEnemySpawnPosition(collision.position) : null;
        if (spawn != null) {
            // Keep the survivor order (and client render slots) stable. The replacement
            // is a new instance, and cannot move until the next accepted turn.
            session.getEnemies().add(collision.index, new Enemy(
                    collision.enemy.getId() + "-replacement-" + session.getTurnCount(), spawn));
        }
        events.add(new EnemyDefeated(collision.index, collision.position, spawn));
    }

    /** Pick a legal, unoccupied floor, preferring cells well away from the entrance.
     * The farthest half of enemy-reachable candidates gives seeded variety without
     * immediately placing the new enemy back next to the hero. If that component
     * has no available floor, fall back to any legal floor (e.g. a portal-separated area).
     */
    Position chooseEnemySpawnPosition(Position killedAt) {
        List<Position> eligible = new ArrayList<>();
        Maze maze = session.getMaze();
        Map<Position, Integer> distance = new HashMap<>();
        ArrayDeque<Position> queue = new ArrayDeque<>();
        distance.put(maze.getEntrance(), 0);
        queue.add(maze.getEntrance());
        while (!queue.isEmpty()) {
            Position current = queue.remove();
            for (Position next : EnemyMovementUtils.getNeighbors(current, maze)) {
                if (!distance.containsKey(next)) {
                    distance.put(next, distance.get(current) + 1);
                    queue.add(next);
                }
            }
        }
        List<Position> reachable = new ArrayList<>();
        for (int y = 0; y < maze.getHeight(); y++) {
            for (int x = 0; x < maze.getWidth(); x++) {
                Position candidate = new Position(y, x);
                if (maze.cellAt(candidate).getCellType() == CellType.FLOOR
                        && !candidate.equals(killedAt)
                        && !candidate.equals(session.getHero().getPosition())
                        && !enemyAt(candidate)
                        && session.getGems().stream().noneMatch(g -> g.getPosition().equals(candidate))) {
                    eligible.add(candidate);
                    if (distance.containsKey(candidate)) reachable.add(candidate);
                }
            }
        }
        if (!reachable.isEmpty()) {
            reachable.sort(java.util.Comparator.comparingInt((Position p) -> distance.get(p)).reversed());
            return reachable.get(random.chooseIndex((reachable.size() + 1) / 2));
        }
        return eligible.isEmpty() ? null : eligible.get(random.chooseIndex(eligible.size()));
    }

    private void finish(GameStatus status, List<GameEvent> events) {
        session.finish(status);
        events.add(new GameEnded(status));
    }

    private void moveEnemies() {
        // Stable list order; earlier enemies' moves are visible to later enemies.
        for (Enemy enemy : session.getEnemies()) {
            Position next = strategy.nextPosition(enemy, session, random);
            if (!inBounds(next) || next.equals(enemy.getPosition())) continue;
            Position current = enemy.getPosition();
            if (Math.abs(current.getX() - next.getX()) + Math.abs(current.getY() - next.getY()) != 1) continue;
            CellType type = session.getMaze().cellAt(next).getCellType();
            if (type == CellType.WALL || type == CellType.WELL || type == CellType.LOOPHOLE || enemyAt(next)) continue;
            enemy.moveTo(next);
        }
    }

    private void spawnGem(List<GameEvent> events) {
        Maze maze = session.getMaze();
        List<Position> eligible = new ArrayList<>();
        for (int y = 0; y < maze.getHeight(); y++) {
            for (int x = 0; x < maze.getWidth(); x++) {
                Position p = new Position(y, x);
                if (maze.cellAt(p).getCellType() != CellType.FLOOR
                        || p.equals(session.getHero().getPosition())
                        || enemyAt(p)) continue;
                if (session.getGems().stream().noneMatch(g -> g.getPosition().equals(p))) eligible.add(p);
            }
        }
        if (spawner.shouldAttemptSpawn(session.getGems().size(), gemLimit, probability, eligible)) {
            Position p = spawner.chooseSpawnPosition(eligible);
            session.getGems().add(new Gem(p));
            events.add(new GemSpawned(p));
        }
    }
}
