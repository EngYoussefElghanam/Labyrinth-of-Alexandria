package com.alexu.cse223.labyrinth.adapter.maze;

import static org.junit.jupiter.api.Assertions.*;

import com.alexu.cse223.labyrinth.domain.model.CellType;
import com.alexu.cse223.labyrinth.domain.model.Maze;
import com.alexu.cse223.labyrinth.domain.model.Position;
import com.alexu.cse223.labyrinth.api.dto.MazeSummaryDto;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class MazeSourceTest {
    private final JsonMazeSource source = new JsonMazeSource();

    @Test
    void loadsPackagedMazesWithCorrectDimensionsAndCoordinates() {
        Maze first = source.load("alexandria-1");
        Maze second = source.load("alexandria-2");

        assertEquals(20, first.getWidth());
        assertEquals(16, first.getHeight());
        assertEquals(new Position(1, 1), first.getEntrance());
        assertEquals(CellType.WELL, first.cellAt(new Position(8, 10)).getCellType());
        assertEquals(22, second.getWidth());
        assertEquals(18, second.getHeight());
        assertEquals(new Position(1, 1), second.getEntrance());
    }

    @Test
    void listsMazeCatalogueInConfiguredOrder() {
        List<String> ids = new ArrayList<>(List.of("alexandria-1", "alexandria-2", "alexandria-3"));
        addIds(ids, "easy", 17);
        addIds(ids, "hard", 16);
        addIds(ids, "medium", 17);
        List<MazeSummaryDto> expected = ids.stream()
                .map(source::load)
                .map(maze -> new MazeSummaryDto(maze.getId(), maze.getWidth(), maze.getHeight()))
                .toList();

        assertEquals(expected, source.listAvailable());
    }

    private static void addIds(List<String> ids, String difficulty, int count) {
        for (int i = 1; i <= count; i++) {
            ids.add("generated-" + difficulty + "-" + String.format("%02d", i));
        }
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
