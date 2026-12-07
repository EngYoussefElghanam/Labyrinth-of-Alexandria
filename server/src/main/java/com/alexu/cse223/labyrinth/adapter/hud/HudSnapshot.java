package com.alexu.cse223.labyrinth.adapter.hud;

import com.alexu.cse223.labyrinth.domain.model.GameStatus;
import com.alexu.cse223.labyrinth.domain.model.Position;

/** Immutable HUD read model shared by the projector and facade. */
public record HudSnapshot(
        int lives,
        int gemsCollected,
        int turns,
        Position position,
        GameStatus status,
        String levelId,
        String compass) {}
