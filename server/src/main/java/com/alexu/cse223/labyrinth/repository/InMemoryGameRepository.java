package com.alexu.cse223.labyrinth.repository;

import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

import com.alexu.cse223.labyrinth.domain.model.GameSession;

public class InMemoryGameRepository implements GameRepository {
    private final GameRegistry registry;

    public InMemoryGameRepository() {
        this(GameRegistry.getInstance());
    }

    public InMemoryGameRepository(GameRegistry registry) {
        this.registry = Objects.requireNonNull(registry, "registry must not be null");
    }

    @Override
    public Optional<GameSession> findById(UUID id) {
        if (id == null)
            return Optional.empty();

        return Optional.ofNullable(registry.getSessions().get(id));
    }

    @Override
    public void save(GameSession session) {
        Objects.requireNonNull(session, "session must not be null");
        registry.getSessions().put(session.getId(), session);
    }

    @Override
    public void deleteById(UUID id) {
        if (id == null)
            return;

        registry.getSessions().remove(id);
    }
}
