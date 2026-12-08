package com.alexu.cse223.labyrinth.domain.creation;

import static org.junit.jupiter.api.Assertions.*;

import com.alexu.cse223.labyrinth.domain.model.Position;
import org.junit.jupiter.api.Test;

class EnemyFactoryTest {
    @Test
    void createsDistinctEnemiesAtRequestedPositions() {
        EnemyFactory factory = new EnemyFactory();
        Position position = new Position(2, 3);

        var first = factory.create(position);
        var second = factory.create(position);

        assertEquals(position, first.getPosition());
        assertNotEquals(first.getId(), second.getId());
    }

    @Test
    void rejectsNullPosition() {
        assertThrows(NullPointerException.class, () -> new EnemyFactory().create(null));
    }
}
