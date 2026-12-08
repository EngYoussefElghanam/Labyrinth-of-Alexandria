package com.alexu.cse223.labyrinth.api.dto;

import com.alexu.cse223.labyrinth.domain.model.GameStatus;
import java.time.Duration;
import java.util.List;
import java.util.UUID;

/** Public immutable view of current game state. */
public record GameStateDto(
        UUID id,
        String mazeId,
        GameStatus status,
        PositionDto heroPosition,
        int lives,
        int turnCount,
        int gemsCollected,
        List<PositionDto> enemies,
        List<PositionDto> gems,
        Duration elapsed) {}
