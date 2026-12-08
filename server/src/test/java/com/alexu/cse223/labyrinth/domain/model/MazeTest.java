package com.alexu.cse223.labyrinth.domain.model;

import static org.junit.jupiter.api.Assertions.*;

import com.alexu.cse223.labyrinth.adapter.maze.LegacyTextMazeAdapter;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class MazeTest {
    private final LegacyTextMazeAdapter adapter = new LegacyTextMazeAdapter();

    @Test
    void acceptsReachableMazeAndReturnsDefensiveCellCopies() {
        Maze maze = adapter.adapt("valid", List.of(
                "########", "#E....X#", "#......#", "#......#",
                "#......#", "#......#", "#......#", "########"));
        Cell[][] copy = maze.getCells();
        copy[1][1] = new Cell(new Position(1, 1), CellType.WALL);

        assertEquals(CellType.ENTRANCE, maze.cellAt(new Position(1, 1)).getCellType());
    }

    @Test
    void rejectsUnreachableExit() {
        assertThrows(IllegalStateException.class, () -> adapter.adapt("blocked", List.of(
                "########", "#E#...X#", "########", "#......#",
                "#......#", "#......#", "#......#", "########")));
    }

    @Test
    void rejectsMultipleEntrances() {
        assertThrows(IllegalStateException.class, () -> adapter.adapt("two-entrances", List.of(
                "########", "#E...X.#", "#..E...#", "#......#",
                "#......#", "#......#", "#......#", "########")));
    }

    @Test
    void requiresReciprocalPortalPairsForEveryLoophole() {
        Cell[][] cells = cells("########", "#E.P..X#", "#......#", "#......#",
                "#......#", "#......#", "#......#", "########");
        assertThrows(IllegalStateException.class, () -> new Maze(
                "unpaired", 8, 8, cells, new Position(1, 1), List.of(new Position(1, 6)), Map.of()));
    }

    private Cell[][] cells(String... rows) {
        Cell[][] cells = new Cell[rows.length][rows[0].length()];
        for (int y = 0; y < rows.length; y++) {
            for (int x = 0; x < rows[y].length(); x++) {
                char symbol = rows[y].charAt(x);
                CellType type = switch (symbol) {
                    case '#' -> CellType.WALL;
                    case 'E' -> CellType.ENTRANCE;
                    case 'X' -> CellType.EXIT;
                    case 'P' -> CellType.LOOPHOLE;
                    default -> CellType.FLOOR;
                };
                cells[y][x] = new Cell(new Position(y, x), type);
            }
        }
        return cells;
    }
}
