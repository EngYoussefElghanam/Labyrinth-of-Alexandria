package com.alexu.cse223.labyrinth.repository;

import java.util.Optional;
import java.util.UUID;

import com.alexu.cse223.labyrinth.domain.model.GameSession;

public interface GameRepository {
    Optional<GameSession> findById(UUID id);

    void save(GameSession session);

    void deleteById(UUID id);
}
