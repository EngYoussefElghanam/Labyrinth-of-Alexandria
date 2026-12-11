package com.alexu.cse223.labyrinth.api.dto;

import com.alexu.cse223.labyrinth.domain.model.GameStatus;
import java.time.Duration;
import java.util.List;

/** Dynamic game data returned after a move; static maze identity/layout is sent separately. */
/**
 * Game-state fields returned for a completed or rejected move.
 *
 * @param status lifecycle state
 * @param heroPosition hero coordinate
 * @param lives remaining lives
 * @param turnCount accepted turns
 * @param gemsCollected collected gem total
 * @param enemies current enemy coordinates
 * @param gems current gem coordinates
 * @param elapsed elapsed play time
 */
public record MoveStateDto(
        GameStatus status,
        PositionDto heroPosition,
        int lives,
        int turnCount,
        int gemsCollected,
        List<PositionDto> enemies,
        List<PositionDto> gems,
        Duration elapsed) {}
