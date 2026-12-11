package com.alexu.cse223.labyrinth.adapter.dto;

import com.alexu.cse223.labyrinth.adapter.hud.HudSnapshot;
import com.alexu.cse223.labyrinth.api.dto.*;
import com.alexu.cse223.labyrinth.domain.engine.TurnOutcome;
import com.alexu.cse223.labyrinth.domain.events.*;
import com.alexu.cse223.labyrinth.domain.model.Cell;
import com.alexu.cse223.labyrinth.domain.model.GameState;
import com.alexu.cse223.labyrinth.domain.model.Maze;
import com.alexu.cse223.labyrinth.domain.model.Position;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;

/** Maps domain and adapter read models to stable public JSON DTOs. */
@Component
public class GameDtoAdapter {
    public GameStateDto toGameDto(GameState state) {
        return new GameStateDto(
                state.getGameId(),
                state.getMazeId(),
                state.getStatus(),
                position(state.getHeroPosition()),
                state.getLives(),
                state.getTurnCount(),
                state.getGemsCollected(),
                positions(state.getEnemies()),
                positions(state.getGems()),
                state.getElapsed());
    }

    public HudDto toHudDto(HudSnapshot hud) {
        return new HudDto(
                hud.lives(),
                hud.gemsCollected(),
                hud.turns(),
                position(hud.position()),
                hud.status(),
                hud.levelId(),
                hud.compass());
    }

    public MazeSummaryDto toMazeDto(MazeSummaryDto summary) {
        return summary;
    }

    public TurnResultDto toTurnDto(TurnOutcome outcome, HudSnapshot hud) {
        return new TurnResultDto(
                outcome.accepted(),
                outcome.rejection().name(),
                toMoveStateDto(outcome.state()),
                outcome.events().stream().map(this::toEventDto).toList(),
                toHudDto(hud));
    }

    private MoveStateDto toMoveStateDto(GameState state) {
        return new MoveStateDto(
                state.getStatus(),
                position(state.getHeroPosition()),
                state.getLives(),
                state.getTurnCount(),
                state.getGemsCollected(),
                positions(state.getEnemies()),
                positions(state.getGems()),
                state.getElapsed());
    }

    public GameEventDto toEventDto(GameEvent event) {
        Map<String, Object> data = new LinkedHashMap<>();
        if (event instanceof HeroMoved e) {
            data.put("from", position(e.from()));
            data.put("to", position(e.to()));
        } else if (event instanceof LifeLost e) data.put("remainingLives", e.remainingLives());
        else if (event instanceof EnemyDefeated e) {
            data.put("enemyIndex", e.enemyIndex());
            data.put("collisionPosition", position(e.collisionPosition()));
            if (e.replacementPosition() != null)
                data.put("replacementPosition", position(e.replacementPosition()));
        } else if (event instanceof GemCollected e) {
            data.put("remainingLives", e.remainingLives());
            data.put("totalGemsCollected", e.totalGemsCollected());
        } else if (event instanceof TeleportedThroughLoophole e) {
            data.put("from", position(e.from()));
            data.put("to", position(e.to()));
        } else if (event instanceof GameEnded e) data.put("status", e.status().name());
        else if (event instanceof GemSpawned e) data.put("position", position(e.position()));
        else if (event instanceof TurnCompleted e) {
            data.put("turnNumber", e.turnNumber());
        }
        return new GameEventDto(event.getClass().getSimpleName(), Map.copyOf(data));
    }

    private PositionDto position(Position p) {
        return new PositionDto(p.getX(), p.getY());
    }

    private List<PositionDto> positions(List<Position> values) {
        return values.stream().map(this::position).toList();
    }
    public MazeLayoutDto toLayoutDto(Maze maze) {
    List<String> rows = new java.util.ArrayList<>();
    for (Cell[] row : maze.getCells()) {
        StringBuilder sb = new StringBuilder();
        for (Cell cell : row) {
            sb.append(switch (cell.getCellType()) {
                case WALL -> '#'; case FLOOR -> '.'; case ENTRANCE -> 'E';
                case EXIT -> 'X'; case WELL -> 'W'; case LOOPHOLE -> 'P';
            });
        }
        rows.add(sb.toString());
    }
    var portals = maze.getPortals().entrySet().stream()
            .map(e -> new MazeLayoutDto.PortalDto(position(e.getKey()), position(e.getValue())))
            .toList();
    return new MazeLayoutDto(maze.getId(), maze.getWidth(), maze.getHeight(), rows,
            position(maze.getEntrance()), positions(maze.getExits()), portals);
}
}
