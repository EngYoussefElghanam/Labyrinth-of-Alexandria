package com.alexu.cse223.labyrinth.domain.creation;

import com.alexu.cse223.labyrinth.domain.model.Enemy;
import com.alexu.cse223.labyrinth.domain.model.Position;
import java.util.Objects;
import java.util.UUID;

public class EnemyFactory {
    public Enemy create(Position position) {
        Objects.requireNonNull(position, "position must not be null");
        String id = "enemy-" + UUID.randomUUID();
        return new Enemy(id, position);
    }
}
