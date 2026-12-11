package com.alexu.cse223.labyrinth.facade;

import com.alexu.cse223.labyrinth.adapter.hud.HudSnapshot;
import com.alexu.cse223.labyrinth.api.dto.MazeSummaryDto;
import com.alexu.cse223.labyrinth.domain.engine.TurnOutcome;
import com.alexu.cse223.labyrinth.domain.model.Direction;
import com.alexu.cse223.labyrinth.domain.model.GameState;
import com.alexu.cse223.labyrinth.domain.model.Maze;
import java.util.List;
import java.util.UUID;

/** Provides game and maze operations to the HTTP layer. */
public interface GameFacade {
    /** Starts a game using the supplied settings.
     * @param cmd maze, difficulty, player name, and optional seed
     * @return initial state of the new game
     * @throws IllegalArgumentException if required settings are invalid
     */
    GameState startGame(StartGameCommand cmd);

    /** Applies one movement attempt.
     * @param id id of the game
     * @param dir direction to move
     * @return result and events of the turn
     * @throws IllegalArgumentException if the game id or direction is invalid
     */
    TurnOutcome move(UUID id, Direction dir);

    /** Reads a game's current state.
     * @param id id of the game
     * @return current state
     * @throws IllegalArgumentException if the game id is unknown
     */
    GameState getGame(UUID id);

    /** Reads a game's current HUD values.
     * @param id id of the game
     * @return current HUD snapshot
     * @throws IllegalArgumentException if the game id is unknown
     */
    HudSnapshot getHud(UUID id);

    /** Starts a fresh game using the settings of an existing game.
     * @param id id of the game to restart
     * @return initial state of the replacement game
     * @throws IllegalArgumentException if the game id is unknown
     */
    GameState restart(UUID id);

    /** Deletes a game and its runtime state.
     * @param id id of the game to delete
     * @throws IllegalArgumentException if the game id is unknown
     */
    void delete(UUID id);

    /** Lists the available mazes.
     * @return maze ids and dimensions
     */
    List<MazeSummaryDto> listMazes();

    /** Loads one maze by id.
     * @param mazeId maze catalogue id
     * @return maze definition
     * @throws IllegalArgumentException if the id is unknown or invalid
     */
    Maze getMaze(String mazeId);
}
