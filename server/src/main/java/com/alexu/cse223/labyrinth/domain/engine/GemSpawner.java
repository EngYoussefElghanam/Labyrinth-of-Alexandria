package com.alexu.cse223.labyrinth.domain.engine;

import com.alexu.cse223.labyrinth.domain.random.RandomSource;
import com.alexu.cse223.labyrinth.domain.model.Position;
import java.util.List;

public class GemSpawner {
    private final RandomSource randomSource;

    public GemSpawner(RandomSource sourceForGame) {
        this.randomSource = sourceForGame;
    }

    public boolean passesSpawnChance(double spawnProbability) {
        return spawnProbability > randomSource.getRandom();
    }

    public boolean hasRoomForGem(int gemsOnBoard, int gemLimit) {
        return (gemsOnBoard < gemLimit);
    }

    public boolean shouldAttemptSpawn(int gemsOnBoard, int gemLimit, double spawnProbability,
            List<Position> eligiblePositions) {
        return hasRoomForGem(gemsOnBoard, gemLimit) && !eligiblePositions.isEmpty()
                && passesSpawnChance(spawnProbability);

    }

    public Position chooseSpawnPosition(List<Position> eligiblePositions) {
        int chosenIndex = randomSource.chooseIndex(eligiblePositions.size());
        return eligiblePositions.get(chosenIndex);
    }
}
