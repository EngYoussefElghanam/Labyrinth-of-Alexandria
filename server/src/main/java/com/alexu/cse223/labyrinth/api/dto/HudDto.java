package com.alexu.cse223.labyrinth.api.dto;

import com.alexu.cse223.labyrinth.domain.model.GameStatus;

/** HUD values projected from server state and events. */
/**
 * Current presentation values displayed by the game HUD.
 *
 * @param lives remaining lives
 * @param gemsCollected collected gem total
 * @param turns completed turns
 * @param position hero coordinate
 * @param status game lifecycle state
 * @param levelId selected difficulty
 * @param compass bearing toward the nearest exit
 */
public record HudDto(
        int lives,
        int gemsCollected,
        int turns,
        PositionDto position,
        GameStatus status,
        String levelId,
        String compass) {}
