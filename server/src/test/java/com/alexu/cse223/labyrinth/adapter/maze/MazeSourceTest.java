package com.alexu.cse223.labyrinth.adapter.maze;

import static org.junit.jupiter.api.Assertions.*;

import com.alexu.cse223.labyrinth.domain.model.CellType;
import com.alexu.cse223.labyrinth.domain.model.Maze;
import com.alexu.cse223.labyrinth.domain.model.Position;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import org.junit.jupiter.api.Test;

class MazeSourceTest {
    private final JsonMazeSource source = new JsonMazeSource();

    @Test
    void loadsPackagedMazesWithCorrectDimensionsAndCoordinates() {
        Maze first = source.load("karnak-the-sun-court");
        Maze second = source.load("luxor-the-hidden-sanctuary");

        assertEquals(20, first.getWidth());
        assertEquals(16, first.getHeight());
        assertEquals(new Position(1, 1), first.getEntrance());
        assertEquals(CellType.WELL, first.cellAt(new Position(8, 10)).getCellType());
        assertEquals(22, second.getWidth());
        assertEquals(18, second.getHeight());
        assertEquals(new Position(1, 1), second.getEntrance());
    }

    @Test
    void listsMazeCatalogueInConfiguredOrder() throws IOException {
        List<String> ids;
        try (InputStream input = getClass().getResourceAsStream("/mazes/index.json")) {
            assertNotNull(input);
            JsonNode mazeIds = new ObjectMapper().readTree(input).path("mazes");
            ids = new java.util.ArrayList<>();
            mazeIds.forEach(id -> ids.add(id.asText()));
        }
        List<MazeSummary> expected = ids.stream()
                .map(source::load)
                .map(maze -> new MazeSummary(maze.getId(), maze.getWidth(), maze.getHeight()))
                .toList();

        assertEquals(expected, source.listAvailable());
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
