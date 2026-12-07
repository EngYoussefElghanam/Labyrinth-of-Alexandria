package com.labyrinth.application;

import com.labyrinth.application.ApplicationErrors.*;
import com.labyrinth.domain.*;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Single application entry point (Facade). Orchestrates Student 1's repository / maze source /
 * builder and Student 2's engine / events / HUD. Contains no game rules itself.
 *
 * ASSUMED signatures on other students' types are marked ASSUMED; align them with Students 1 and 2.
 */
@Service
public class DefaultGameFacade implements GameFacade {

    private final GameRepository repo;          // Student 1
    private final MazeSource mazeSource;        // Student 1
    private final GameSessionBuilder builder;   // Student 1 (uses EnemyFactory + your strategy registry)
    private final GameEngine engine;            // Student 2
    private final GameEventPublisher events;    // Student 2
    private final HudProjector hud;             // Student 2

    public DefaultGameFacade(GameRepository repo, MazeSource mazeSource, GameSessionBuilder builder,
                             GameEngine engine, GameEventPublisher events, HudProjector hud) {
        this.repo = repo;
        this.mazeSource = mazeSource;
        this.builder = builder;
        this.engine = engine;
        this.events = events;
        this.hud = hud;
    }

    @Override
    public GameState startGame(StartGameCommand cmd) {
        long seed = cmd.seed() != null ? cmd.seed() : ThreadLocalRandom.current().nextLong();
        GameSession session = createSession(cmd.mazeId(), cmd.playerName(), cmd.levelId(), seed);
        repo.save(session);
        events.publish(new GameStarted(session.id()));          // ASSUMED event type
        return session.snapshot();                              // ASSUMED: read-only GameState
    }

    @Override
    public TurnOutcome move(UUID id, Direction dir) {
        GameSession session = find(id);
        if (session.status() != GameStatus.IN_PROGRESS) {       // WON / LOST -> 409, nothing changes
            throw new GameFinishedException(id);
        }
        TurnOutcome outcome;
        try {
            outcome = engine.playTurn(session, dir);            // publishes events internally (Observer)
        } catch (IllegalMoveException e) {                      // ASSUMED: wall / off-grid, no turn consumed
            throw new InvalidMoveException(e.getMessage());
        }
        repo.save(session);
        return outcome;
    }

    @Override
    public GameState getGame(UUID id) {
        return find(id).snapshot();
    }

    @Override
    public HudSnapshot getHud(UUID id) {
        return hud.snapshot(find(id));                          // ASSUMED: projector exposes current read model
    }

    /** Fresh playable session, same maze / level / player / seed (decision D02). */
    @Override
    public GameState restart(UUID id) {
        GameSession old = find(id);
        GameSession fresh = createSession(old.mazeId(), old.playerName(), old.levelId(), old.seed());
        repo.deleteById(id);
        repo.save(fresh);
        events.publish(new GameStarted(fresh.id()));
        return fresh.snapshot();                                // NOTE: new session id
    }

    @Override
    public void delete(UUID id) {
        find(id);                                               // 404 if unknown
        repo.deleteById(id);
    }

    @Override
    public List<MazeSummary> listMazes() {
        return mazeSource.listAvailable();
    }

    // ---------- helpers ----------

    private GameSession find(UUID id) {
        return repo.findById(id).orElseThrow(() -> new GameNotFoundException(id));
    }

    private GameSession createSession(String mazeId, String player, String levelId, long seed) {
        Maze maze;
        try {
            maze = mazeSource.load(mazeId);
        } catch (NoSuchElementException e) {                    // ASSUMED: unknown maze id
            throw new MazeNotFoundException(mazeId);
        } catch (IllegalArgumentException e) {                  // ASSUMED: failed validation (size, entrance, exit...)
            throw new InvalidRequestException(e.getMessage());
        }
        try {
            return builder.withMaze(maze).withPlayer(player)    // withPlayer ASSUMED (diagram shows player in build())
                .withLevel(levelId).withSeed(seed).build();
        } catch (IllegalArgumentException e) {                  // ASSUMED: unknown levelId in strategy registry
            throw new InvalidRequestException(e.getMessage());
        }
    }
}
