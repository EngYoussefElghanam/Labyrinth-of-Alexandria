package com.alexu.cse223.labyrinth.domain.engine;

import com.alexu.cse223.labyrinth.domain.model.Position;
import com.alexu.cse223.labyrinth.domain.random.RandomSource;
import java.util.List;

/** Separates spawn probability, capacity and random placement from the turn engine. */
public class GemSpawner {
    private final RandomSource randomSource;

    /**
     * Uses the random source already owned by the game engine.
     *
     * @param sourceForGame random stream shared with the engine
     */
    public GemSpawner(RandomSource sourceForGame) {
        this.randomSource = sourceForGame;
    }

    /**
     * Draws a uniform value and compares it with the requested probability.
     *
     * @param spawnProbability spawn threshold in the interval [0, 1]
     * @return true when the random value is below the threshold
     */
    public boolean passesSpawnChance(double spawnProbability) {
        return spawnProbability > randomSource.getRandom();
    }

    /**
     * Checks whether another gem fits under the configured board limit.
     *
     * @param gemsOnBoard number currently present
     * @param gemLimit maximum allowed number
     * @return true when the current count is below the limit
     */
    public boolean hasRoomForGem(int gemsOnBoard, int gemLimit) {
        return (gemsOnBoard < gemLimit);
    }

    /**
     * Checks capacity and candidate availability before drawing the spawn chance.
     *
     * @param gemsOnBoard number of gems currently present
     * @param gemLimit maximum simultaneous gems
     * @param spawnProbability probability threshold for a spawn
     * @param eligiblePositions free floor cells where a gem may appear
     * @return true when all conditions pass and a spawn should be attempted
     */
    public boolean shouldAttemptSpawn(
            int gemsOnBoard, int gemLimit, double spawnProbability, List<Position> eligiblePositions) {
        return hasRoomForGem(gemsOnBoard, gemLimit)
                && !eligiblePositions.isEmpty()
                && passesSpawnChance(spawnProbability);
    }

    /**
     * Uniformly selects a position from the supplied candidates.
     *
     * @param eligiblePositions nonempty list of spawnable cells
     * @return selected cell
     * @throws IllegalArgumentException if no candidates are available
     */
    public Position chooseSpawnPosition(List<Position> eligiblePositions) {
        int chosenIndex = randomSource.chooseIndex(eligiblePositions.size());
        return eligiblePositions.get(chosenIndex);
    }
}
