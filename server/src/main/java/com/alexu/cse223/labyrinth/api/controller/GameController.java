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

/** Resource-oriented HTTP boundary; all application actions go through GameFacade. */
@RestController
@RequestMapping("/api/games")
public class GameController {
    private final GameFacade facade;
    private final GameDtoAdapter adapter;

    public GameController(GameFacade facade, GameDtoAdapter adapter) {
        this.facade = facade;
        this.adapter = adapter;
    }

    @PostMapping
    public ResponseEntity<GameStateDto> create(@RequestBody CreateGameRequest request) {
        var state = facade.startGame(
                new StartGameCommand(request.mazeId(), request.levelId(), request.playerName(), request.seed()));
        return ResponseEntity.created(URI.create("/api/games/" + state.getGameId()))
                .body(adapter.toGameDto(state)); // retrun
    }

    @GetMapping("/{id}")
    public GameStateDto get(@PathVariable UUID id) {
        return adapter.toGameDto(facade.getGame(id));
    }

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

    @GetMapping("/{id}/hud")
    public HudDto hud(@PathVariable UUID id) {
        return adapter.toHudDto(facade.getHud(id));
    }

    @PostMapping("/{id}/restart")
    public GameStateDto restart(@PathVariable UUID id) {
        return adapter.toGameDto(facade.restart(id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        facade.delete(id);
        return ResponseEntity.noContent().build();
    }
}
