package com.alexu.cse223.labyrinth.api.dto;

import com.alexu.cse223.labyrinth.domain.model.GameStatus;

/** HUD values projected from server state and events. */
public record HudDto(
        int lives,
        int gemsCollected,
        int turns,
        PositionDto position,
        GameStatus status,
        String levelId,
        String compass) {}
