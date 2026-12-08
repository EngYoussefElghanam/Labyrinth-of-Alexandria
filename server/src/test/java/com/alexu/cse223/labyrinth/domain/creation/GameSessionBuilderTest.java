package com.alexu.cse223.labyrinth.domain.creation;

import static org.junit.jupiter.api.Assertions.*;

import com.alexu.cse223.labyrinth.adapter.maze.LegacyTextMazeAdapter;
import com.alexu.cse223.labyrinth.domain.model.GameStatus;
import java.util.List;
import org.junit.jupiter.api.Test;

class GameSessionBuilderTest {
    @Test
    void buildsSessionUsingEntranceDefaultsAndSuppliedConfiguration() {
        var maze = new LegacyTextMazeAdapter().adapt("builder", List.of(
                "########", "#E...X.#", "#......#", "#......#",
                "#......#", "#......#", "#......#", "########"));

        var session = new GameSessionBuilder(new EnemyFactory())
                .withMaze(maze)
                .withPlayerName("Ada")
                .withLevel("EASY")
                .withSeed(17)
                .build();

        assertEquals("Ada", session.getPlayerName());
        assertEquals("EASY", session.getLevelId());
        assertEquals(17, session.getSeed());
        assertEquals(maze.getEntrance(), session.getHero().getPosition());
        assertEquals(3, session.getHero().getLives());
        assertEquals(GameStatus.IN_PROGRESS, session.getStatus());
    }

    @Test
    void requiresMazeAndLevel() {
        var builder = new GameSessionBuilder(new EnemyFactory());
        assertThrows(NullPointerException.class, builder::build);
    }
}
