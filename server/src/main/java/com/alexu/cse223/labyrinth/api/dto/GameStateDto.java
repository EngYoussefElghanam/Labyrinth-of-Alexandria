package com.alexu.cse223.labyrinth.api.dto;

import com.alexu.cse223.labyrinth.domain.model.GameStatus;
import java.time.Duration;
import java.util.List;
import java.util.UUID;

/** Public immutable view of current game state. */
/**
 * Public JSON representation of a complete game snapshot.
 *
 * @param id game identifier
 * @param mazeId maze identifier
 * @param status lifecycle state
 * @param heroPosition hero coordinate
 * @param lives lives remaining
 * @param turnCount accepted turns
 * @param gemsCollected collected gem total
 * @param enemies enemy coordinates
 * @param gems current gem coordinates
 * @param elapsed elapsed play time
 */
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
