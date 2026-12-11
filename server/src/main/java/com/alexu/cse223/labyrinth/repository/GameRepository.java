package com.alexu.cse223.labyrinth.repository;

import com.alexu.cse223.labyrinth.domain.model.GameSession;
import java.util.Optional;
import java.util.UUID;

/** Persistence boundary for active game sessions. */
public interface GameRepository {
    /**
     * Looks up a session by its identifier.
     *
     * @param id game identifier; null yields an empty result
     * @return session when present
     */
    Optional<GameSession> findById(UUID id);

    /**
     * Stores the supplied session under its identifier.
     *
     * @param session game session to store
     * @throws NullPointerException if session is null
     */
    void save(GameSession session);

    /**
     * Removes a session if one is stored under the supplied identifier.
     *
     * @param id identifier to remove; null is ignored
     */
    void deleteById(UUID id);
}
