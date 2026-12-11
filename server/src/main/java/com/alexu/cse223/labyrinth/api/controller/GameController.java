package com.alexu.cse223.labyrinth.api.controller;

import com.alexu.cse223.labyrinth.adapter.dto.GameDtoAdapter;
import com.alexu.cse223.labyrinth.api.dto.*;
import com.alexu.cse223.labyrinth.domain.model.Direction;
import com.alexu.cse223.labyrinth.facade.GameFacade;
import com.alexu.cse223.labyrinth.facade.StartGameCommand;
import java.net.URI;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/** Resource-oriented HTTP boundary; all application actions go through {@link GameFacade}. */
@RestController
@RequestMapping("/api/games")
public class GameController {
    private final GameFacade facade;
    private final GameDtoAdapter adapter;

    /**
     * Connects game operations to their HTTP and JSON representations.
     *
     * @param facade application operations for starting and managing games
     * @param adapter mapper from domain state to response DTOs
     */
    public GameController(GameFacade facade, GameDtoAdapter adapter) {
        this.facade = facade;
        this.adapter = adapter;
    }

    /**
     * Creates a game resource and returns its URI in the Location header.
     *
     * @param request maze, difficulty, player name, and optional seed
     * @return created game representation and resource location
     * @throws IllegalArgumentException if the request cannot create a valid game
     */
    @PostMapping
    public ResponseEntity<GameStateDto> create(@RequestBody CreateGameRequest request) {
        var state = facade.startGame(
                new StartGameCommand(request.mazeId(), request.levelId(), request.playerName(), request.seed()));
        return ResponseEntity.created(URI.create("/api/games/" + state.getGameId()))
                .body(adapter.toGameDto(state)); // retrun
    }

    /**
     * Reads the current state of one game.
     *
     * @param id UUID from the game resource URI
     * @return current game representation
     * @throws com.alexu.cse223.labyrinth.api.error.GameNotFoundException if the id is unknown
     */
    @GetMapping("/{id}")
    public GameStateDto get(@PathVariable UUID id) {
        return adapter.toGameDto(facade.getGame(id));
    }

    /**
     * Applies one cardinal movement attempt and returns resulting events and HUD values.
     *
     * @param id UUID from the game resource URI
     * @param request direction to attempt
     * @return move outcome, state, ordered events, and HUD snapshot
     * @throws IllegalArgumentException if the direction is missing or invalid
     * @throws com.alexu.cse223.labyrinth.api.error.GameNotFoundException if the id is unknown
     */
    @PostMapping("/{id}/moves")
    public TurnResultDto move(@PathVariable UUID id, @RequestBody MoveRequest request) {
        Direction direction;
        try {
            direction = Direction.valueOf(request.direction().trim().toUpperCase(java.util.Locale.ROOT));
        } catch (RuntimeException error) {
            throw new IllegalArgumentException("direction must be UP, DOWN, LEFT, or RIGHT");
        }
        var outcome = facade.move(id, direction);
        return adapter.toTurnDto(outcome, facade.getHud(id));
    }

    /**
     * Reads the HUD projection for a game.
     *
     * @param id UUID from the game resource URI
     * @return current HUD representation
     * @throws com.alexu.cse223.labyrinth.api.error.GameNotFoundException if the id is unknown
     */
    @GetMapping("/{id}/hud")
    public HudDto hud(@PathVariable UUID id) {
        return adapter.toHudDto(facade.getHud(id));
    }

    /**
     * Replaces a finished or active game with a fresh session and new identifier.
     *
     * @param id UUID of the existing game
     * @return state of the replacement game
     * @throws com.alexu.cse223.labyrinth.api.error.GameNotFoundException if the id is unknown
     */
    @PostMapping("/{id}/restart")
    public GameStateDto restart(@PathVariable UUID id) {
        return adapter.toGameDto(facade.restart(id));
    }

    /**
     * Deletes a game resource and its runtime state.
     *
     * @param id UUID of the game to delete
     * @return empty response with status 204
     * @throws com.alexu.cse223.labyrinth.api.error.GameNotFoundException if the id is unknown
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        facade.delete(id);
        return ResponseEntity.noContent().build();
    }
}
