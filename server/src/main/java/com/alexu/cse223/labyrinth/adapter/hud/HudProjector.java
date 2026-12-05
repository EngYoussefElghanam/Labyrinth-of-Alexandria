package com.alexu.cse223.labyrinth.adapter.hud;

import com.alexu.cse223.labyrinth.domain.events.GameEvent;
import com.alexu.cse223.labyrinth.domain.events.GameEventObserver;
import com.alexu.cse223.labyrinth.domain.events.GemCollected;
import com.alexu.cse223.labyrinth.domain.events.LifeLost;
import com.alexu.cse223.labyrinth.domain.events.TurnCompleted;

public class HudProjector implements GameEventObserver {
    private int remainingLives;
    private int totalGemsCollected;
    private int completedTurns;

    public HudProjector(int startingLives) {
        this.remainingLives = startingLives;
        this.totalGemsCollected = 0;
        this.completedTurns = 0;
    }

    @Override
    public void onGameEvent(GameEvent event) {
        if (event instanceof LifeLost lifeLost) {
            remainingLives = lifeLost.remainingLives();
        } else if (event instanceof GemCollected gemCollected) {
            remainingLives = gemCollected.remainingLives();
            totalGemsCollected = gemCollected.totalGemsCollected();
        } else if (event instanceof TurnCompleted turnCompleted) {
            completedTurns = turnCompleted.turnNumber();
        }
    }

    public int getRemainingLives() {
        return remainingLives;
    }

    public int getTotalGemsCollected() {
        return totalGemsCollected;
    }

    public int getCompletedTurns() {
        return completedTurns;
    }
}