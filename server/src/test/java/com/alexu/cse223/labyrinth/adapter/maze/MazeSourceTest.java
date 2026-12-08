package com.alexu.cse223.labyrinth.adapter.maze;

import static org.junit.jupiter.api.Assertions.*;

import com.alexu.cse223.labyrinth.domain.model.CellType;
import com.alexu.cse223.labyrinth.domain.model.Maze;
import com.alexu.cse223.labyrinth.domain.model.Position;
import java.util.List;
import org.junit.jupiter.api.Test;

class MazeSourceTest {
    private final JsonMazeSource source = new JsonMazeSource();

    @Test
    void loadsBothPackagedMazesWithCorrectDimensionsAndCoordinates() {
        Maze first = source.load("alexandria-1");
        Maze second = source.load("alexandria-2");

        assertEquals(12, first.getWidth());
        assertEquals(10, first.getHeight());
        assertEquals(new Position(1, 1), first.getEntrance());
        assertEquals(CellType.LOOPHOLE, first.cellAt(new Position(3, 7)).getCellType());
        assertEquals(14, second.getWidth());
        assertEquals(12, second.getHeight());
        assertEquals(new Position(1, 1), second.getEntrance());
    }

    @Test
    void listsMazeCatalogueInConfiguredOrder() {
        assertEquals(
                List.of(
                        new com.alexu.cse223.labyrinth.api.dto.MazeSummaryDto("alexandria-1", 12, 10),
                        new com.alexu.cse223.labyrinth.api.dto.MazeSummaryDto("alexandria-2", 14, 12)),
                source.listAvailable());
    }

    @Test
    void rejectsUnknownIdsAndMissingResources() {
        assertThrows(IllegalArgumentException.class, () -> source.load("../application"));
        assertThrows(IllegalArgumentException.class, () -> source.load("not-a-maze"));
    }

    @Test
    void rejectsGridRowsWithWrongWidth() {
        JsonMazeSource invalidSource = new JsonMazeSource("/bad-mazes/");
        assertThrows(IllegalArgumentException.class, () -> invalidSource.load("bad-grid"));
    }
}
