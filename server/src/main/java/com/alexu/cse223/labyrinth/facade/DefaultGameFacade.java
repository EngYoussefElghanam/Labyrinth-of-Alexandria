package com.alexu.cse223.labyrinth.facade;

import com.alexu.cse223.labyrinth.adapter.hud.HudProjector;
import com.alexu.cse223.labyrinth.adapter.hud.HudSnapshot;
import com.alexu.cse223.labyrinth.adapter.maze.MazeSource;
import com.alexu.cse223.labyrinth.api.dto.MazeSummaryDto;
import com.alexu.cse223.labyrinth.api.error.GameAlreadyFinishedException;
import com.alexu.cse223.labyrinth.api.error.GameNotFoundException;
import com.alexu.cse223.labyrinth.api.error.IllegalMoveException;
import com.alexu.cse223.labyrinth.api.error.InvalidMazeException;
import com.alexu.cse223.labyrinth.api.error.MazeNotFoundException;
import com.alexu.cse223.labyrinth.domain.creation.GameSessionBuilder;
import com.alexu.cse223.labyrinth.domain.engine.GameEngine;
import com.alexu.cse223.labyrinth.domain.engine.TurnOutcome;
import com.alexu.cse223.labyrinth.domain.events.InProcessGameEventPublisher;
import com.alexu.cse223.labyrinth.domain.model.*;
import com.alexu.cse223.labyrinth.domain.random.SeededRandomSource;
import com.alexu.cse223.labyrinth.domain.strategy.EnemyStrategyRegistry;
import com.alexu.cse223.labyrinth.repository.GameRepository;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;

/** Application facade that coordinates session creation, the engine, storage, and HUD. */
@Service
public class DefaultGameFacade implements GameFacade {
    private final GameRepository repository;
    private final MazeSource mazeSource;
    private final ObjectProvider<GameSessionBuilder> builders;
    private final EnemyStrategyRegistry strategies;
    private final ConcurrentHashMap<UUID, Runtime> runtimes = new ConcurrentHashMap<>();

    public DefaultGameFacade(
            GameRepository repository,
            MazeSource mazeSource,
            ObjectProvider<GameSessionBuilder> builders,
            EnemyStrategyRegistry strategies) {
        this.repository = repository;
        this.mazeSource = mazeSource;
        this.builders = builders;
        this.strategies = strategies;
    }

    @Override
    public GameState startGame(StartGameCommand command) {
        if (command == null) throw new IllegalArgumentException("Request is required");
        long seed = command.seed() == null ? ThreadLocalRandom.current().nextLong() : command.seed();
        GameSession session = createSession(command.mazeId(), command.playerName(), command.levelId(), seed);
        install(session);
        return session.snapshot();
    }

    @Override
    public TurnOutcome move(UUID id, Direction direction) {
        GameSession session = find(id);
        if (direction == null) throw new IllegalArgumentException("Direction is required");
        if (session.getStatus() != GameStatus.IN_PROGRESS) throw new GameAlreadyFinishedException();
        TurnOutcome result = runtime(id).engine.playTurn(direction);
        if (result.rejection() != TurnOutcome.Rejection.NONE)
            throw new IllegalMoveException(
                    "Move rejected: " + result.rejection().name());
        repository.save(session);
        return result;
    }

    @Override
    public GameState getGame(UUID id) {
        return find(id).snapshot();
    }

    @Override
    public HudSnapshot getHud(UUID id) {
        find(id);
        return runtime(id).hud.snapshot();
    }

    @Override
    public GameState restart(UUID id) {
        GameSession old = find(id);
        GameSession fresh = createSession(old.getMaze().getId(), old.getPlayerName(), old.getLevelId(), old.getSeed());
        repository.deleteById(id);
        runtimes.remove(id);
        install(fresh);
        return fresh.snapshot();
    }

    @Override
    public void delete(UUID id) {
        find(id);
        repository.deleteById(id);
        runtimes.remove(id);
    }

    @Override
    public List<MazeSummaryDto> listMazes() {
        return mazeSource.listAvailable();
    }

    private GameSession find(UUID id) {
        if (id == null) throw new IllegalArgumentException("Game id is required");
        return repository.findById(id).orElseThrow(() -> new GameNotFoundException(id));
    }

    private Runtime runtime(UUID id) {
        Runtime found = runtimes.get(id);
        if (found == null) throw new IllegalStateException("Runtime unavailable for game " + id);
        return found;
    }

    private void install(GameSession session) {
        InProcessGameEventPublisher publisher = new InProcessGameEventPublisher();
        HudProjector hud = new HudProjector(session);
        publisher.subscribe(hud);
        GameEngine engine = new GameEngine(session, strategies.resolve(session.getLevelId()), publisher, 0.15, 3);
        repository.save(session);
        runtimes.put(session.getId(), new Runtime(engine, hud));
    }

    private GameSession createSession(String mazeId, String playerName, String levelId, long seed) {
        if (mazeId == null || mazeId.isBlank()) throw new IllegalArgumentException("mazeId is required");
        if (levelId == null || levelId.isBlank()) throw new IllegalArgumentException("levelId is required");
        Maze maze;
        try {
            maze = mazeSource.load(mazeId);
        } catch (NoSuchElementException e) {
            throw new InvalidMazeException("Unknown maze: " + mazeId);
        } catch (IllegalArgumentException e) {
            if (e.getMessage() != null && e.getMessage().startsWith("Maze file not found:"))
                throw new MazeNotFoundException(mazeId);
            throw new InvalidMazeException(e.getMessage());
        }
        try {
            List<Position> spawnCells = new java.util.ArrayList<>();
            for (int y = 0; y < maze.getHeight(); y++)
                for (int x = 0; x < maze.getWidth(); x++) {
                    Position p = new Position(y, x);
                    if (maze.cellAt(p).getCellType() == CellType.FLOOR
                            && !p.equals(maze.getEntrance())
                            && !maze.getExits().contains(p)) spawnCells.add(p);
                }
            SeededRandomSource placementRandom = new SeededRandomSource(seed);
            List<Position> enemyPositions = new java.util.ArrayList<>();
            int enemyCount = Math.min(2, spawnCells.size());
            for (int i = 0; i < enemyCount; i++)
                enemyPositions.add(spawnCells.remove(placementRandom.chooseIndex(spawnCells.size())));
            return builders.getObject()
                    .withMaze(maze)
                    .withPlayerName(playerName == null || playerName.isBlank() ? "Player" : playerName)
                    .withLevel(levelId)
                    .withSeed(seed)
                    .withEnemyPositions(enemyPositions)
                    .build();
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(e.getMessage(), e);
        }
    }

    private record Runtime(GameEngine engine, HudProjector hud) {} //youssef

    @Override
public Maze getMaze(String mazeId) {
    if (mazeId == null || mazeId.isBlank()) throw new IllegalArgumentException("mazeId is required");
    try {
        return mazeSource.load(mazeId);
    } catch (IllegalArgumentException e) {
        if (e.getMessage() != null && e.getMessage().startsWith("Maze file not found:"))
            throw new MazeNotFoundException(mazeId);
        throw new InvalidMazeException(e.getMessage());
    }
}
}
