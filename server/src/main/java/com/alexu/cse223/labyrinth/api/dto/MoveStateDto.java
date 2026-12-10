package com.alexu.cse223.labyrinth.api.dto;

import com.alexu.cse223.labyrinth.domain.model.GameStatus;
import java.time.Duration;
import java.util.List;

/** Dynamic game data returned after a move; static maze identity/layout is sent separately. */
public record MoveStateDto(
        GameStatus status,
        PositionDto heroPosition,
        int lives,
        int turnCount,
        int gemsCollected,
        List<PositionDto> enemies,
        List<PositionDto> gems,
        Duration elapsed) {}
