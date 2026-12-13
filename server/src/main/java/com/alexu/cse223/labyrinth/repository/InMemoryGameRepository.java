package com.alexu.cse223.labyrinth.repository;

import com.alexu.cse223.labyrinth.domain.model.GameSession;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/** Stores game sessions in the shared in-memory registry. */
public class InMemoryGameRepository implements GameRepository {
    private final GameRegistry registry;

    /** Creates a repository backed by the application registry. */
    public InMemoryGameRepository() {
        this(GameRegistry.getInstance());
    }

    /** Creates a repository backed by the given registry.
     * @param registry registry used to store sessions
     * @throws NullPointerException if the registry is null
     */
    private InMemoryGameRepository(GameRegistry registry) {
        this.registry = Objects.requireNonNull(registry, "registry must not be null");
    }

    /** Looks up a session by id.
     * @param id game id to find
     * @return the session when present, or empty when the id is null or unknown
     */
    @Override
    public Optional<GameSession> findById(UUID id) {
        if (id == null) return Optional.empty();

        return Optional.ofNullable(registry.getSessions().get(id));
    }

    /** Stores or replaces a session using its game id.
     * @param session session to store
     * @throws NullPointerException if the session is null
     */
    @Override
    public void save(GameSession session) {
        Objects.requireNonNull(session, "session must not be null");
        registry.getSessions().put(session.getId(), session);
    }

    /** Removes a session; a null id has no effect.
     * @param id game id to remove
     */
    @Override
    public void deleteById(UUID id) {
        if (id == null) return;

        registry.getSessions().remove(id);
    }
}
