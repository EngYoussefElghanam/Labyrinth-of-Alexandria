package com.alexu.cse223.labyrinth.domain.engine;

import org.junit.jupiter.api.Test;

import com.alexu.cse223.labyrinth.domain.model.Position;
import com.alexu.cse223.labyrinth.domain.random.SeededRandomSource;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;

public class GemSpawnerTest {
    SeededRandomSource source = new SeededRandomSource(191006L);
    GemSpawner spawner = new GemSpawner(source);

    @Test
    void checksZeroAndFullSpawnChance() {
        boolean passesAtZero = spawner.passesSpawnChance(0.0);
        assertEquals(false, passesAtZero);
        boolean passesAtHundred = spawner.passesSpawnChance(1.0);
        assertEquals(true, passesAtHundred);
    }

    @Test
    void noEligiblePositionsSkipsRandomDraw() {
        SeededRandomSource untouchedSource = new SeededRandomSource(191006L);
        List<Position> positions = new ArrayList<>();
        assertEquals(false, spawner.shouldAttemptSpawn(2, 3, 1.0, positions));
        double nextDrawAfterAttempt = source.getRandom();
        double expectedFirstDraw = untouchedSource.getRandom();
        assertEquals(expectedFirstDraw, nextDrawAfterAttempt);
    }

    @Test
    void gemLimitReachedSkipsRandomDraw() {
        SeededRandomSource untouchedSource = new SeededRandomSource(191006L);
        List<Position> positions = List.of(new Position(0, 0));
        assertEquals(false, spawner.shouldAttemptSpawn(3, 3, 1.0, positions));
        double nextDrawAfterAttempt = source.getRandom();
        double expectedFirstDraw = untouchedSource.getRandom();
        assertEquals(expectedFirstDraw, nextDrawAfterAttempt);
    }

    @Test
    void allowsSpawnAndChoosesOnlyEligiblePosition() {
        Position onlyEligiblePosition = new Position(0, 0);
        List<Position> positions = List.of(onlyEligiblePosition);
        assertEquals(true, spawner.shouldAttemptSpawn(2, 3, 1.0, positions));
        assertEquals(onlyEligiblePosition, spawner.chooseSpawnPosition(positions));
    }
}
