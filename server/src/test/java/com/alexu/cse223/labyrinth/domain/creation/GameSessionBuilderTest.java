package com.alexu.cse223.labyrinth.domain.creation;

import static org.junit.jupiter.api.Assertions.*;

import com.alexu.cse223.labyrinth.adapter.maze.LegacyTextMazeAdapter;
import com.alexu.cse223.labyrinth.domain.model.GameStatus;
import com.alexu.cse223.labyrinth.domain.model.Gem;
import com.alexu.cse223.labyrinth.domain.model.Position;
import java.util.List;
import java.util.Set;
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

    @Test
    void buildsSessionWithConfiguredLivesEnemiesAndGems() {
        var maze = new LegacyTextMazeAdapter().adapt("configured", List.of(
                "########", "#E...X.#", "#......#", "#......#",
                "#......#", "#......#", "#......#", "########"));
        var enemyPosition = new Position(2, 2);
        var gem = new Gem(new Position(3, 3));

        var session = new GameSessionBuilder(new EnemyFactory())
                .withMaze(maze)
                .withLevel("MEDIUM")
                .withMaxLives(4)
                .withEnemyPositions(List.of(enemyPosition))
                .withGems(Set.of(gem))
                .build();

        assertEquals(4, session.getHero().getLives());
        assertEquals(enemyPosition, session.getEnemies().get(0).getPosition());
        assertEquals(Set.of(gem), session.getGems());
    }
}
