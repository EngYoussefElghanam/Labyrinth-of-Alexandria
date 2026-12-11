package com.alexu.cse223.labyrinth.domain.creation;

import com.alexu.cse223.labyrinth.domain.model.Enemy;
import com.alexu.cse223.labyrinth.domain.model.Position;
import java.util.Objects;
import java.util.UUID;

/** Creates enemies with unique ids. */
public class EnemyFactory {
    /** Creates a factory for game enemies. */
    public EnemyFactory() {}

    /** Creates an enemy at the given position.
     * @param position initial enemy position
     * @return new enemy with a generated id
     * @throws NullPointerException if the position is null
     */
    public Enemy create(Position position) {
        Objects.requireNonNull(position, "position must not be null");
        String id = "enemy-" + UUID.randomUUID();
        return new Enemy(id, position);
    }
}
