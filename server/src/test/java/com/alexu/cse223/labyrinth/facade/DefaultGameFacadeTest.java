package com.alexu.cse223.labyrinth.facade;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.alexu.cse223.labyrinth.adapter.maze.MazeSource;
import com.alexu.cse223.labyrinth.api.dto.MazeSummaryDto;
import com.alexu.cse223.labyrinth.api.error.GameAlreadyFinishedException;
import com.alexu.cse223.labyrinth.api.error.GameNotFoundException;
import com.alexu.cse223.labyrinth.api.error.IllegalMoveException;
import com.alexu.cse223.labyrinth.api.error.InvalidMazeException;
import com.alexu.cse223.labyrinth.api.error.MazeNotFoundException;
import com.alexu.cse223.labyrinth.domain.creation.EnemyFactory;
import com.alexu.cse223.labyrinth.domain.creation.GameSessionBuilder;
import com.alexu.cse223.labyrinth.domain.model.*;
import com.alexu.cse223.labyrinth.domain.strategy.RandomWalkStrategy;
import com.alexu.cse223.labyrinth.domain.strategy.EnemyStrategyRegistry;
import com.alexu.cse223.labyrinth.repository.GameRepository;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.ObjectProvider;

class DefaultGameFacadeTest {
    private final GameRepository repository = mock(GameRepository.class);
    private final MazeSource mazeSource = mock(MazeSource.class);
    private final ObjectProvider<GameSessionBuilder> builders = mock(ObjectProvider.class);
    private final EnemyStrategyRegistry strategies = new EnemyStrategyRegistry();
    private final DefaultGameFacade facade = new DefaultGameFacade(repository, mazeSource, builders, strategies);
    private final Map<UUID, GameSession> sessions = new ConcurrentHashMap<>();

    private void configureGameCreation() {
        when(mazeSource.load("maze-a")).thenReturn(maze());
        when(builders.getObject()).thenAnswer(invocation -> new GameSessionBuilder(new EnemyFactory()));
        when(repository.findById(any())).thenAnswer(invocation -> Optional.ofNullable(sessions.get(invocation.getArgument(0))));
        doAnswer(invocation -> {
                    GameSession session = invocation.getArgument(0);
                    sessions.put(session.getId(), session);
                    return null;
                })
                .when(repository)
                .save(any());
        doAnswer(invocation -> {
                    sessions.remove(invocation.getArgument(0));
                    return null;
                })
                .when(repository)
                .deleteById(any());
        strategies.register("EASY", (enemy, session, random) -> enemy.getPosition());
    }

    @Test
    void returnsMazeCatalogueFromSource() {
        List<MazeSummaryDto> mazes = List.of(new MazeSummaryDto("maze-a", 8, 8));
        when(mazeSource.listAvailable()).thenReturn(mazes);
        assertEquals(mazes, facade.listMazes());
    }

    @Test
    void unknownGameIsReportedAsNotFound() {
        UUID id = UUID.randomUUID();
        when(repository.findById(id)).thenReturn(Optional.empty());
        assertThrows(GameNotFoundException.class, () -> facade.getGame(id));
    }

    @Test
    void startsMovesReadsAndRestartsGame() {
        configureGameCreation();
        var started = facade.startGame(new StartGameCommand("maze-a", "easy", "Ada", 17L));
        assertEquals(3, started.getLives());
        assertEquals(2, started.getEnemies().size());
        assertEquals("maze-a", facade.getMaze("maze-a").getId());
        assertEquals(started.getHeroPosition(), facade.getHud(started.getGameId()).position());

        assertThrows(IllegalMoveException.class, () -> facade.move(started.getGameId(), Direction.UP));
        var moved = facade.move(started.getGameId(), Direction.DOWN);
        assertTrue(moved.accepted());
        assertEquals(1, moved.state().getTurnCount());

        var restarted = facade.restart(started.getGameId());
        assertNotEquals(started.getGameId(), restarted.getGameId());
        assertEquals(0, restarted.getTurnCount());
    }

    @Test
    void validatesStartMoveAndMazeRequests() {
        assertThrows(IllegalArgumentException.class, () -> facade.startGame(null));
        assertThrows(IllegalArgumentException.class,
                () -> facade.startGame(new StartGameCommand("", "EASY", "Ada", 1L)));
        assertThrows(IllegalArgumentException.class,
                () -> facade.startGame(new StartGameCommand("maze-a", "", "Ada", 1L)));
        when(mazeSource.load("missing")).thenThrow(new IllegalArgumentException("Maze file not found: missing"));
        when(mazeSource.load("broken")).thenThrow(new IllegalArgumentException("Invalid maze data"));
        assertThrows(MazeNotFoundException.class,
                () -> facade.startGame(new StartGameCommand("missing", "EASY", "Ada", 1L)));
        assertThrows(InvalidMazeException.class,
                () -> facade.startGame(new StartGameCommand("broken", "EASY", "Ada", 1L)));
        assertThrows(IllegalArgumentException.class,
                () -> facade.move(null, Direction.UP));
        assertThrows(IllegalArgumentException.class,
                () -> facade.getMaze(" "));
        assertThrows(InvalidMazeException.class,
                () -> facade.getMaze("broken"));
    }

    @Test
    void deletesGamesAndRejectsMovesAfterTerminalState() {
        configureGameCreation();
        var started = facade.startGame(new StartGameCommand("maze-a", "EASY", "Ada", 18L));
        UUID id = started.getGameId();
        // Move onto the exit after placing the hero beside it in a directly controlled session.
        when(repository.findById(id)).thenAnswer(invocation -> Optional.of(sessionAtExit()));
        assertThrows(GameAlreadyFinishedException.class, () -> facade.move(id, Direction.RIGHT));

        facade.delete(id);
        when(repository.findById(id)).thenReturn(Optional.empty());
        assertThrows(GameNotFoundException.class, () -> facade.getGame(id));
    }

    private static GameSession sessionAtExit() {
        Maze maze = maze();
        GameSession session = new GameSession("Ada", maze, new Hero(new Position(7, 6), 1),
                new ArrayList<>(), Set.of(), "EASY", 18L);
        session.finish(GameStatus.WON);
        return session;
    }

    private static Maze maze() {
        Cell[][] cells = new Cell[8][8];
        for (int y = 0; y < 8; y++) {
            for (int x = 0; x < 8; x++) {
                cells[y][x] = new Cell(new Position(y, x), CellType.FLOOR);
            }
        }
        cells[0][0] = new Cell(new Position(0, 0), CellType.ENTRANCE);
        cells[7][7] = new Cell(new Position(7, 7), CellType.EXIT);
        return new Maze("maze-a", 8, 8, cells, new Position(0, 0), List.of(new Position(7, 7)), Map.of());
    }
}
