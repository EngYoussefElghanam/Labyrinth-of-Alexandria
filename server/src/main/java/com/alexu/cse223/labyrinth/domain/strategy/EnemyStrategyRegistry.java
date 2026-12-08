package com.alexu.cse223.labyrinth.domain.strategy;

import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public final class EnemyStrategyRegistry {
    // The concurrentHashMap allows multiple thread
    private final Map<String, EnemyMovementStrategy> byLevel = new ConcurrentHashMap<>();

    /** Registers or replaces a strategy for a normalized level identifier. */
    public void register(String levelId, EnemyMovementStrategy strategy) {
        Objects.requireNonNull(strategy, "strategy");
        byLevel.put(normalize(levelId), strategy);
    }

    /** Returns the strategy registered for a level, or throws if it is unknown. */
    public EnemyMovementStrategy resolve(String levelId) {
        EnemyMovementStrategy strategy = byLevel.get(normalize(levelId));

        if (strategy == null) {
            throw new IllegalArgumentException("Unknown level: " + levelId);
        }

        return strategy;
    }

    /** Returns an immutable snapshot of registered level identifiers. */
    public Set<String> levels() {
        // Set copy of makes a copy of key that copy is immutable
        return Set.copyOf(byLevel.keySet());
    }

    private static String normalize(String levelId) {
        Objects.requireNonNull(levelId, "levelId");

        if (levelId.isBlank()) {
            throw new IllegalArgumentException("Level id must not be blank");
        }

        return levelId.trim().toUpperCase(Locale.ROOT);
    }
}
