package com.alexu.cse223.labyrinth.domain.strategy;

import static org.junit.jupiter.api.Assertions.*;

import com.alexu.cse223.labyrinth.domain.model.*;
import com.alexu.cse223.labyrinth.domain.random.RandomSource;
import com.alexu.cse223.labyrinth.domain.random.SeededRandomSource;
import java.util.*;
import org.junit.jupiter.api.Test;

class EnemyMovementStrategyTest {
    private static final RandomSource FIRST = new RandomSource() {
        public double getRandom() {
            return 0;
        }

        public int chooseIndex(int size) {
            return 0;
        }
    };
    private final Maze maze = openMaze();

    @Test
    void easyChoosesUniformIndexFromLegalNeighborsAndNeverOccupiedCell() {
        GameSession session = session(new Position(3, 3), List.of(new Position(3, 2)));
        Enemy enemy = session.getEnemies().get(0);
        Position destination = new RandomWalkStrategy().nextPosition(enemy, session, FIRST);
        assertEquals(1, Math.abs(destination.getX() - 3) + Math.abs(destination.getY() - 3));
        assertNotEquals(new Position(3, 2), destination);
    }

    @Test
    void mediumChasesInsideRadiusAndWalksRandomlyOutside() {
        GameSession near = session(new Position(3, 4), List.of());
        Enemy enemy = near.getEnemies().get(0);
        assertEquals(new Position(3, 4), new GreedyChaseStrategy(5).nextPosition(enemy, near, FIRST));
        GameSession far = session(new Position(3, 7), List.of());
        assertEquals(
                new Position(2, 3),
                new GreedyChaseStrategy(0).nextPosition(far.getEnemies().get(0), far, FIRST));
    }

    @Test
    void hardFindsShortestTraversablePath() {
        GameSession session = session(new Position(5, 3), List.of());
        assertEquals(
                new Position(4, 3),
                new ShortestPathChaseStrategy()
                        .nextPosition(session.getEnemies().get(0), session, FIRST));
    }

    @Test
    void hardUsesInjectedRandomFallbackWhenHeroIsUnreachable() {
        Cell[][] cells = floorCells();
        for (int x = 0; x < 8; x++) cells[2][x] = new Cell(new Position(2, x), CellType.WALL);
        cells[7][7] = new Cell(new Position(7, 7), CellType.FLOOR);
        cells[0][1] = new Cell(new Position(0, 1), CellType.EXIT);
        Maze divided = new Maze("divided", 8, 8, cells, new Position(0, 0), List.of(new Position(0, 1)), Map.of());
        GameSession session = new GameSession("test", divided, new Hero(new Position(3, 3), 3),
                List.of(new Enemy("e", new Position(1, 3)), new Enemy("blocker", new Position(1, 2))), Set.of(), "HARD", 4);
        assertEquals(new Position(0, 3), new ShortestPathChaseStrategy()
                .nextPosition(session.getEnemies().get(0), session, FIRST));
    }

    @Test
    void hardFallbackIsDeterministicForTheSameSeedAndAvoidsIllegalNeighbors() {
        GameSession a = dividedSession(), b = dividedSession();
        Position first = new ShortestPathChaseStrategy().nextPosition(a.getEnemies().get(0), a,
                new com.alexu.cse223.labyrinth.domain.random.SeededRandomSource(91));
        Position second = new ShortestPathChaseStrategy().nextPosition(b.getEnemies().get(0), b,
                new com.alexu.cse223.labyrinth.domain.random.SeededRandomSource(91));
        assertEquals(first, second);
        assertTrue(EnemyMovementUtils.getLegalNeighbors(a.getEnemies().get(0), a).contains(first));
    }

    @Test
    void allStrategiesAreRepeatableOnTheSameSeededMaze() {
        List<EnemyMovementStrategy> strategies = List.of(
                new RandomWalkStrategy(), new GreedyChaseStrategy(), new ShortestPathChaseStrategy());

        for (EnemyMovementStrategy strategy : strategies) {
            GameSession firstSession = seededSession();
            GameSession secondSession = seededSession();
            Position first = strategy.nextPosition(
                    firstSession.getEnemies().get(0), firstSession,
                    new SeededRandomSource(firstSession.getSeed()));
            Position second = strategy.nextPosition(
                    secondSession.getEnemies().get(0), secondSession,
                    new SeededRandomSource(secondSession.getSeed()));

            assertEquals(first, second, strategy.getClass().getSimpleName() + " must be repeatable");
            assertTrue(EnemyMovementUtils.getLegalNeighbors(
                            firstSession.getEnemies().get(0), firstSession)
                    .contains(first));
        }
    }

    private static GameSession seededSession() {
        Position enemy = new Position(3, 3);
        Position hero = new Position(7, 7);
        return new GameSession("seeded", openMaze(), new Hero(hero, 3),
                List.of(new Enemy("e", enemy)), Set.of(), "HARD", 2026L);
    }

    private static GameSession dividedSession() {
        Cell[][] cells = floorCells();
        for (int x = 0; x < 8; x++) cells[2][x] = new Cell(new Position(2, x), CellType.WALL);
        cells[7][7] = new Cell(new Position(7, 7), CellType.FLOOR);
        cells[0][1] = new Cell(new Position(0, 1), CellType.EXIT);
        Maze divided = new Maze("divided", 8, 8, cells, new Position(0, 0), List.of(new Position(0, 1)), Map.of());
        return new GameSession("test", divided, new Hero(new Position(3, 3), 3),
                List.of(new Enemy("e", new Position(1, 3)), new Enemy("blocker", new Position(1, 2))), Set.of(), "HARD", 4);
    }

    @Test
    void allStrategiesStayInPlaceWhenTrapped() {
        Cell[][] cells = floorCells();
        Position origin = new Position(3, 3);
        for (Direction d : Direction.values()) {
            Position p = origin.translate(d);
            cells[p.getY()][p.getX()] = new Cell(p, CellType.WALL);
        }
        Maze boxed = new Maze("boxed", 8, 8, cells, new Position(0, 0), List.of(new Position(7, 7)), Map.of());
        GameSession session = new GameSession(
                "test", boxed, new Hero(origin, 3), List.of(new Enemy("e", origin)), Set.of(), "HARD", 1);
        for (EnemyMovementStrategy strategy :
                List.of(new RandomWalkStrategy(), new GreedyChaseStrategy(), new ShortestPathChaseStrategy()))
            assertEquals(origin, strategy.nextPosition(session.getEnemies().get(0), session, FIRST));
    }

    private static GameSession session(Position hero, List<Position> extraEnemies) {
        List<Enemy> enemies = new ArrayList<>();
        enemies.add(new Enemy("e", new Position(3, 3)));
        for (int i = 0; i < extraEnemies.size(); i++) enemies.add(new Enemy("e" + i, extraEnemies.get(i)));
        return new GameSession("test", openMaze(), new Hero(hero, 3), enemies, Set.of(), "HARD", 4);
    }

    private static Maze openMaze() {
        return new Maze("open", 8, 8, floorCells(), new Position(0, 0), List.of(new Position(7, 7)), Map.of());
    }

    private static Cell[][] floorCells() {
        Cell[][] cells = new Cell[8][8];
        for (int y = 0; y < 8; y++)
            for (int x = 0; x < 8; x++) cells[y][x] = new Cell(new Position(y, x), CellType.FLOOR);
        cells[0][0] = new Cell(new Position(0, 0), CellType.ENTRANCE);
        cells[7][7] = new Cell(new Position(7, 7), CellType.EXIT);
        return cells;
    }
}
