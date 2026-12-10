package com.alexu.cse223.labyrinth.api.dto;

import java.util.List;

/** Final state and ordered events for a move attempt. */
public record TurnResultDto(boolean accepted, String rejection, MoveStateDto state, List<GameEventDto> events, HudDto hud) {}
