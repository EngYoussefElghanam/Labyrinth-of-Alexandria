package com.alexu.cse223.labyrinth.facade;

import com.alexu.cse223.labyrinth.adapter.hud.HudSnapshot;
import com.alexu.cse223.labyrinth.api.dto.MazeSummaryDto;
import com.alexu.cse223.labyrinth.domain.engine.TurnOutcome;
import com.alexu.cse223.labyrinth.domain.model.Direction;
import com.alexu.cse223.labyrinth.domain.model.GameState;
import com.alexu.cse223.labyrinth.domain.model.Maze;
import java.util.List;
import java.util.UUID;

public interface GameFacade {
    GameState startGame(StartGameCommand cmd);

    TurnOutcome move(UUID id, Direction dir);

    GameState getGame(UUID id);

    HudSnapshot getHud(UUID id);

    GameState restart(UUID id);

    void delete(UUID id);

    List<MazeSummaryDto> listMazes();

    Maze getMaze(String mazeId);
}
