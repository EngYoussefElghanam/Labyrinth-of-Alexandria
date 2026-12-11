package com.alexu.cse223.labyrinth.api.dto;

import java.util.List;

/** Final state and ordered events for a move attempt. */
/**
 * Move response containing acceptance, resulting state, events, and HUD values.
 *
 * @param accepted whether the move consumed a turn
 * @param rejection rejection code or NONE
 * @param state resulting state
 * @param events events published for the turn
 * @param hud current HUD projection
 */
public record TurnResultDto(boolean accepted, String rejection, MoveStateDto state, List<GameEventDto> events, HudDto hud) {}
