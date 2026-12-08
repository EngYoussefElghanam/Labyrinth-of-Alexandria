package com.alexu.cse223.labyrinth.adapter.hud;

import com.alexu.cse223.labyrinth.domain.events.*;
import com.alexu.cse223.labyrinth.domain.model.*;
import java.util.Comparator;

/** Per-session read model: consumes events, never changes game rules. */
public class HudProjector implements GameEventObserver {
    private int remainingLives;
    private int totalGemsCollected;
    private int completedTurns;
    private Position position;
    private GameStatus status = GameStatus.IN_PROGRESS;
    private final Maze maze;
    private final String levelId;

    /** Legacy constructor for observers that only need counters. */
    public HudProjector(int startingLives) {
        remainingLives = startingLives;
        maze = null;
        levelId = null;
    }

    /** Initializes HUD from the authoritative session before the first move. */
    public HudProjector(GameSession session) {
        maze = session.getMaze();
        levelId = session.getLevelId();
        update(session.snapshot());
    }

    /** Applies each event; the final snapshot also corrects the position after respawn. */
    @Override
    public synchronized void onGameEvent(GameEvent event) {
        if (event instanceof LifeLost e) {
            remainingLives = e.remainingLives();
            if (maze != null) position = maze.getEntrance();
        } else if (event instanceof GemCollected e) {
            remainingLives = e.remainingLives();
            totalGemsCollected = e.totalGemsCollected();
        } else if (event instanceof HeroMoved e) {
            position = e.to();
        } else if (event instanceof TeleportedThroughLoophole e) {
            position = e.to();
        } else if (event instanceof GameEnded e) {
            status = e.status();
        } else if (event instanceof TurnCompleted e) {
            completedTurns = e.turnNumber();
            if (e.state() != null) update(e.state());
        }
    }

    private void update(GameState state) {
        remainingLives = state.getLives();
        totalGemsCollected = state.getGemsCollected();
        completedTurns = state.getTurnCount();
        position = state.getHeroPosition();
        status = state.getStatus();
    }

    /** Current lives. */
    public synchronized int getRemainingLives() {
        return remainingLives;
    }

    /** Total collected gems. */
    public synchronized int getTotalGemsCollected() {
        return totalGemsCollected;
    }

    /** Number of accepted turns. */
    public synchronized int getCompletedTurns() {
        return completedTurns;
    }

    /** Current coordinates. */
    public synchronized Position getPosition() {
        return position;
    }

    /** Game status. */
    public synchronized GameStatus getStatus() {
        return status;
    }

    /** Difficulty identifier. */
    public String getLevelId() {
        return levelId;
    }

    /** Compass bearing to nearest exit by Manhattan distance, ties row then column; not a route. */
    public synchronized String getCompass() {
        if (maze == null || position == null) return "UNKNOWN";
        Position exit = maze.getExits().stream()
                .min(Comparator.comparingInt((Position p) ->
                                Math.abs(p.getX() - position.getX()) + Math.abs(p.getY() - position.getY()))
                        .thenComparingInt(Position::getY)
                        .thenComparingInt(Position::getX))
                .orElseThrow();
        int dy = exit.getY() - position.getY(), dx = exit.getX() - position.getX();
        if (dy == 0 && dx == 0) return "HERE";
        return (dy < 0 ? "N" : dy > 0 ? "S" : "") + (dx < 0 ? "W" : dx > 0 ? "E" : "");
    }

    /** Atomic HUD read for the facade. */
    public synchronized HudSnapshot snapshot() {
        return new HudSnapshot(
                remainingLives, totalGemsCollected, completedTurns, position, status, levelId, getCompass());
    }
}
