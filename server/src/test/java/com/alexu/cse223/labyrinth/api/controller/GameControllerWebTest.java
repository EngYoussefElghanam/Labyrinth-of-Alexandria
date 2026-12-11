package com.alexu.cse223.labyrinth.api.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.alexu.cse223.labyrinth.adapter.dto.GameDtoAdapter;
import com.alexu.cse223.labyrinth.adapter.hud.HudSnapshot;
import com.alexu.cse223.labyrinth.domain.engine.TurnOutcome;
import com.alexu.cse223.labyrinth.api.error.ApiExceptionHandler;
import com.alexu.cse223.labyrinth.api.error.GameAlreadyFinishedException;
import com.alexu.cse223.labyrinth.api.error.GameNotFoundException;
import com.alexu.cse223.labyrinth.domain.model.*;
import com.alexu.cse223.labyrinth.facade.GameFacade;
import java.time.Duration;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(GameController.class)
@Import({ApiExceptionHandler.class, GameDtoAdapter.class})
class GameControllerWebTest {
    @Autowired
    MockMvc mvc;

    @MockBean
    GameFacade facade;

    private final UUID id = UUID.fromString("00000000-0000-0000-0000-000000000001");

    private GameState state() {
        return new GameState(
                id, "maze-1", GameStatus.IN_PROGRESS, new Position(1, 2), 3, 0, 0, List.of(), List.of(), Duration.ZERO);
    }

    @Test
    void createReturnsCreatedGameResource() throws Exception {
        when(facade.startGame(any())).thenReturn(state());
        mvc.perform(post("/api/games")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"mazeId\":\"maze-1\",\"levelId\":\"EASY\",\"playerName\":\"A\",\"seed\":12}"))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/games/" + id))
                .andExpect(jsonPath("$.mazeId").value("maze-1"))
                .andExpect(jsonPath("$.heroPosition.x").value(2));
    }

    @Test
    void getReturnsGameState() throws Exception {
        when(facade.getGame(id)).thenReturn(state());
        mvc.perform(get("/api/games/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"))
                .andExpect(jsonPath("$.lives").value(3));
    }

    @Test
    void moveReturnsDynamicStateAndHudWithoutMazeLayout() throws Exception {
        var next = new GameState(id, "maze-1", GameStatus.IN_PROGRESS, new Position(1, 3),
                3, 1, 0, List.of(), List.of(), Duration.ZERO);
        when(facade.move(id, Direction.RIGHT)).thenReturn(
                new TurnOutcome(TurnOutcome.Rejection.NONE, next, List.of()));
        when(facade.getHud(id)).thenReturn(new HudSnapshot(
                3, 0, 1, new Position(1, 3), GameStatus.IN_PROGRESS, "EASY", "SE"));
        mvc.perform(post("/api/games/" + id + "/moves")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"direction\":\"RIGHT\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accepted").value(true))
                .andExpect(jsonPath("$.state.turnCount").value(1))
                .andExpect(jsonPath("$.hud.turns").value(1))
                .andExpect(jsonPath("$.hud.position.x").value(3))
                .andExpect(jsonPath("$.hud.compass").value("SE"))
                .andExpect(jsonPath("$.state.grid").doesNotExist())
                .andExpect(jsonPath("$.state.mazeId").doesNotExist());
    }

    @Test
    void malformedDirectionReturnsStructuredBadRequest() throws Exception {
        mvc.perform(post("/api/games/" + id + "/moves")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"direction\":\"diagonal\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("BAD_REQUEST"));
    }

    @Test
    void missingGameReturnsStructuredNotFound() throws Exception {
        when(facade.getGame(id)).thenThrow(new GameNotFoundException(id));
        mvc.perform(get("/api/games/" + id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("GAME_NOT_FOUND"))
                .andExpect(jsonPath("$.message").value("Game not found: " + id));
    }

    @Test
    void moveAfterGameEndsReturnsStructuredConflict() throws Exception {
        when(facade.move(id, Direction.RIGHT)).thenThrow(new GameAlreadyFinishedException());
        mvc.perform(post("/api/games/" + id + "/moves")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"direction\":\"RIGHT\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("GAME_FINISHED"));
    }
}
