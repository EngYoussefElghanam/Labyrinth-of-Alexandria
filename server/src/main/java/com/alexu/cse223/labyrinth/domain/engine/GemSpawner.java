package com.alexu.cse223.labyrinth.domain.engine;

import com.alexu.cse223.labyrinth.domain.model.Position;
import com.alexu.cse223.labyrinth.domain.random.RandomSource;
import java.util.List;

/** Separates spawn probability, capacity and random placement from the turn engine. */
public class GemSpawner {
    private final RandomSource randomSource;

    /** Uses the same random source as the engine. */
    public GemSpawner(RandomSource sourceForGame) {
        this.randomSource = sourceForGame;
    }

    /** Draws a uniform random value and compares it with p. */
    public boolean passesSpawnChance(double spawnProbability) {
        return spawnProbability > randomSource.getRandom();
    }

    /** Checks the maximum simultaneous gem count. */
    public boolean hasRoomForGem(int gemsOnBoard, int gemLimit) {
        return (gemsOnBoard < gemLimit);
    }

    /** Short-circuits capacity and availability before drawing randomness. */
    public boolean shouldAttemptSpawn(
            int gemsOnBoard, int gemLimit, double spawnProbability, List<Position> eligiblePositions) {
        return hasRoomForGem(gemsOnBoard, gemLimit)
                && !eligiblePositions.isEmpty()
                && passesSpawnChance(spawnProbability);
    }

    /** Uniformly selects a position from a nonempty candidate list. */
    public Position chooseSpawnPosition(List<Position> eligiblePositions) {
        int chosenIndex = randomSource.chooseIndex(eligiblePositions.size());
        return eligiblePositions.get(chosenIndex);
    }
}
