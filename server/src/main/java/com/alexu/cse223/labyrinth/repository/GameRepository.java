package com.alexu.cse223.labyrinth.repository;

import com.alexu.cse223.labyrinth.domain.model.GameSession;
import java.util.Optional;
import java.util.UUID;

public interface GameRepository {
    Optional<GameSession> findById(UUID id);

    void save(GameSession session);

    void deleteById(UUID id);
}
