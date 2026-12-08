package com.alexu.cse223.labyrinth.domain.engine;

import static org.junit.jupiter.api.Assertions.*;

import com.alexu.cse223.labyrinth.adapter.hud.HudProjector;
import com.alexu.cse223.labyrinth.domain.events.*;
import com.alexu.cse223.labyrinth.domain.model.*;
import com.alexu.cse223.labyrinth.domain.strategy.EnemyMovementStrategy;
import java.util.*;
import org.junit.jupiter.api.Test;

class GameEngineTest {
    private static Position p(int y, int x) {
        return new Position(y, x);
    }

    private static final EnemyMovementStrategy STAY = (e, s, r) -> e.getPosition();

    private GameSession game(List<Enemy> enemies, Set<Gem> gems) {
        Cell[][] cells = new Cell[8][8];
        for (int y = 0; y < 8; y++) for (int x = 0; x < 8; x++) cells[y][x] = new Cell(p(y, x), CellType.FLOOR);
        cells[0][0] = new Cell(p(0, 0), CellType.ENTRANCE);
        cells[0][1] = new Cell(p(0, 1), CellType.WALL);
        cells[1][1] = new Cell(p(1, 1), CellType.WELL);
        cells[2][0] = new Cell(p(2, 0), CellType.LOOPHOLE);
        cells[5][5] = new Cell(p(5, 5), CellType.LOOPHOLE);
        cells[5][6] = new Cell(p(5, 6), CellType.EXIT);
        Maze maze =
                new Maze("test", 8, 8, cells, p(0, 0), List.of(p(5, 6)), Map.of(p(2, 0), p(5, 5), p(5, 5), p(2, 0)));
        return new GameSession("Player", maze, new Hero(maze.getEntrance(), 3), enemies, gems, "EASY", 42L);
    }

    private GameEngine engine(GameSession s, EnemyMovementStrategy strategy, double chance, int limit) {
        return new GameEngine(s, strategy, new InProcessGameEventPublisher(), chance, limit);
    }

    @Test
    void startsWithThreeLivesAndRejectsWallAndBounds() {
        GameSession s = game(List.of(), Set.of());
        GameEngine e = engine(s, STAY, 1, 3);
        assertEquals(3, s.getHero().getLives());
        assertEquals(TurnOutcome.Rejection.WALL, e.playTurn(Direction.RIGHT).rejection());
        assertEquals(
                TurnOutcome.Rejection.OUT_OF_BOUNDS, e.playTurn(Direction.UP).rejection());
        assertEquals(
                TurnOutcome.Rejection.OUT_OF_BOUNDS, e.playTurn(Direction.LEFT).rejection());
        assertEquals(0, s.getTurnCount());
        assertTrue(s.getGems().isEmpty());
        assertTrue(e.playTurn(Direction.DOWN).accepted());
    }

    @Test
    void wellRespawnsAndThirdLossEndsGame() {
        GameSession s = game(List.of(), Set.of());
        GameEngine e = engine(s, STAY, 0, 0);
        for (int i = 0; i < 3; i++) {
            e.playTurn(Direction.DOWN);
            TurnOutcome o = e.playTurn(Direction.RIGHT);
            assertEquals(2 - i, o.state().getLives());
            assertEquals(p(0, 0), o.state().getHeroPosition());
        }
        assertEquals(GameStatus.LOST, s.getStatus());
        assertEquals(6, s.getTurnCount());
        assertEquals(
                TurnOutcome.Rejection.GAME_FINISHED, e.playTurn(Direction.DOWN).rejection());
        assertEquals(6, s.getTurnCount());
    }

    @Test
    void portalOnceThenExitWinsAndStops() {
        GameSession s = game(List.of(), Set.of());
        GameEngine e = engine(s, STAY, 0, 0);
        e.playTurn(Direction.DOWN);
        TurnOutcome teleport = e.playTurn(Direction.DOWN);
        assertEquals(p(5, 5), teleport.state().getHeroPosition());
        assertEquals(
                1L,
                teleport.events().stream()
                        .filter(TeleportedThroughLoophole.class::isInstance)
                        .count());
        TurnOutcome won = e.playTurn(Direction.RIGHT);
        assertEquals(GameStatus.WON, won.state().getStatus());
        assertEquals(3, won.state().getTurnCount());
        assertEquals(
                TurnOutcome.Rejection.GAME_FINISHED, e.playTurn(Direction.LEFT).rejection());
        assertEquals(won.state().getElapsed(), s.snapshot().getElapsed());
    }

    @Test
    void gemRaisesLivesToFiveAndCountsAtCap() {
        GameSession s = game(List.of(), Set.of(new Gem(p(1, 0)), new Gem(p(5, 5)), new Gem(p(4, 5))));
        GameEngine e = engine(s, STAY, 0, 0);
        e.playTurn(Direction.DOWN);
        e.playTurn(Direction.DOWN);
        TurnOutcome o = e.playTurn(Direction.UP);
        assertEquals(5, o.state().getLives());
        assertEquals(3, o.state().getGemsCollected());
        assertTrue(s.getGems().isEmpty());
    }

    @Test
    void guardianBeforeMovementAndAfterMovement() {
        GameSession a = game(List.of(new Enemy("a", p(1, 0))), Set.of());
        assertEquals(2, engine(a, STAY, 0, 0).playTurn(Direction.DOWN).state().getLives());
        GameSession b = game(List.of(new Enemy("b", p(2, 0))), Set.of());
        // Enemy starts on a portal in this defensive test, but moves onto legal floor.
        assertEquals(
                2,
                engine(b, (en, s, r) -> p(1, 0), 0, 0)
                        .playTurn(Direction.DOWN)
                        .state()
                        .getLives());
    }

    @Test
    void teleportCollisionAndRespawnCollisionCostOneLife() {
        GameSession s = game(List.of(new Enemy("a", p(5, 5)), new Enemy("b", p(0, 0))), Set.of());
        GameEngine e = engine(s, STAY, 0, 0);
        e.playTurn(Direction.DOWN);
        TurnOutcome o = e.playTurn(Direction.DOWN);
        assertEquals(2, o.state().getLives());
        assertEquals(p(0, 0), o.state().getHeroPosition());
    }

    @Test
    void illegalEnemyDestinationsAndOverlapAreBlocked() {
        Enemy a = new Enemy("a", p(3, 3)), b = new Enemy("b", p(3, 4));
        GameSession s = game(List.of(a, b), Set.of());
        engine(s, (en, ss, r) -> en == a ? p(3, 4) : p(7, 7), 0, 0).playTurn(Direction.DOWN);
        assertEquals(p(3, 3), a.getPosition());
        assertEquals(p(3, 4), b.getPosition());
    }

    @Test
    void spawnCapAndSeedReplay() {
        GameSession a = game(List.of(), Set.of()), b = game(List.of(), Set.of());
        GameEngine ea = engine(a, STAY, 1, 1), eb = engine(b, STAY, 1, 1);
        for (Direction d : List.of(Direction.DOWN, Direction.UP, Direction.DOWN)) {
            TurnOutcome x = ea.playTurn(d), y = eb.playTurn(d);
            assertEquals(x.state().getGems(), y.state().getGems());
            assertEquals(1, x.state().getGems().size());
            assertFalse(x.state().getGems().contains(x.state().getHeroPosition()));
        }
    }

    @Test
    void publisherAndHudReceiveCommittedStateInOrder() {
        GameSession s = game(List.of(), Set.of(new Gem(p(1, 0))));
        InProcessGameEventPublisher pub = new InProcessGameEventPublisher();
        HudProjector hud = new HudProjector(s);
        List<GameEvent> seen = new ArrayList<>();
        pub.subscribe(hud);
        pub.subscribe(seen::add);
        GameEngine e = new GameEngine(s, STAY, pub, 0, 0);
        TurnOutcome o = e.playTurn(Direction.DOWN);
        assertEquals(o.events(), seen);
        assertInstanceOf(HeroMoved.class, seen.get(0));
        assertInstanceOf(GemCollected.class, seen.get(1));
        assertInstanceOf(TurnCompleted.class, seen.get(2));
        assertEquals(4, hud.getRemainingLives());
        assertEquals(p(1, 0), hud.getPosition());
        assertEquals("SE", hud.getCompass());
        e.playTurn(Direction.RIGHT);
        assertEquals(p(0, 0), hud.getPosition());
        assertEquals(3, hud.getRemainingLives());
    }
}
