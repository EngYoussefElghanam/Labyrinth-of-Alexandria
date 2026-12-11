package com.alexu.cse223.labyrinth.domain.strategy;

import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/** Strategy registry with case-insensitive level keys for runtime difficulty selection. */
public final class EnemyStrategyRegistry {
    // The concurrentHashMap allows multiple thread
    private final Map<String, EnemyMovementStrategy> byLevel = new ConcurrentHashMap<>();

    /** Creates an empty registry. */
    public EnemyStrategyRegistry() {}

    /**
     * Registers or replaces the strategy associated with a level identifier.
     *
     * @param levelId nonblank identifier; matching ignores case and surrounding spaces
     * @param strategy movement implementation for that level
     * @throws NullPointerException if strategy or levelId is null
     * @throws IllegalArgumentException if levelId is blank
     */
    public void register(String levelId, EnemyMovementStrategy strategy) {
        Objects.requireNonNull(strategy, "strategy");
        byLevel.put(normalize(levelId), strategy);
    }

    /**
     * Looks up a strategy using a normalized level identifier.
     *
     * @param levelId difficulty identifier to resolve
     * @return registered movement strategy
     * @throws NullPointerException if levelId is null
     * @throws IllegalArgumentException if levelId is blank or unregistered
     */
    public EnemyMovementStrategy resolve(String levelId) {
        EnemyMovementStrategy strategy = byLevel.get(normalize(levelId));

        if (strategy == null) {
            throw new IllegalArgumentException("Unknown level: " + levelId);
        }

        return strategy;
    }

    /**
     * Returns an immutable snapshot of normalized registered level identifiers.
     *
     * @return set of registered level names
     */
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
