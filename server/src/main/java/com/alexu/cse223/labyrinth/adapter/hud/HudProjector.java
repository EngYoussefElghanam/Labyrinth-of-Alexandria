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

    /** Creates a HUD with only an initial life count.
     * @param startingLives lives before the first event
     */
    public HudProjector(int startingLives) {
        remainingLives = startingLives;
        maze = null;
        levelId = null;
    }

    /** Initializes HUD from the authoritative session before the first move.
     * @param session session used to read the starting HUD values
     */
    public HudProjector(GameSession session) {
        maze = session.getMaze();
        levelId = session.getLevelId();
        update(session.snapshot());
    }

    /** Applies each event; the final snapshot also corrects the position after respawn. */
    /** Updates the HUD values affected by an event.
     * @param event event published by the game engine
     */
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

    /** Returns the hero's remaining lives.
     * @return lives after the latest event
     */
    public synchronized int getRemainingLives() {
        return remainingLives;
    }

    /** Returns the number of gems collected so far.
     * @return collected gem count
     */
    public synchronized int getTotalGemsCollected() {
        return totalGemsCollected;
    }

    /** Returns the number of accepted turns.
     * @return completed turn count
     */
    public synchronized int getCompletedTurns() {
        return completedTurns;
    }

    /** Returns the hero's latest position, or null before a position is known.
     * @return hero position
     */
    public synchronized Position getPosition() {
        return position;
    }

    /** Returns the latest game status.
     * @return current status
     */
    public synchronized GameStatus getStatus() {
        return status;
    }

    /** Returns the difficulty used for this game.
     * @return difficulty id, or null when constructed without a session
     */
    public String getLevelId() {
        return levelId;
    }

    /** Points toward the nearest exit by Manhattan distance; this is not a route around walls.
     * Ties use row order, then column order.
     * @return compass bearing, {@code HERE} at an exit, or {@code UNKNOWN} without a maze or position
     */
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

    /** Returns all current HUD values in one snapshot.
     * @return current HUD snapshotlistMazes
     */
    public synchronized HudSnapshot snapshot() {
        return new HudSnapshot(
                remainingLives, totalGemsCollected, completedTurns, position, status, levelId, getCompass());
    }
}
