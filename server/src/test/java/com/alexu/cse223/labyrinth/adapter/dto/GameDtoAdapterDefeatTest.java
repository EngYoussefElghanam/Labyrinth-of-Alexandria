package com.alexu.cse223.labyrinth.adapter.dto;

import static org.junit.jupiter.api.Assertions.*;

import com.alexu.cse223.labyrinth.domain.events.EnemyDefeated;
import com.alexu.cse223.labyrinth.domain.model.Position;
import org.junit.jupiter.api.Test;

class GameDtoAdapterDefeatTest {
    @Test
    void mapsDefeatedEnemyIndexAndBothPositions() {
        var dto = new GameDtoAdapter().toEventDto(new EnemyDefeated(1, new Position(2, 3), new Position(5, 6)));
        assertEquals("EnemyDefeated", dto.type());
        assertEquals(1, dto.data().get("enemyIndex"));
        assertEquals(new com.alexu.cse223.labyrinth.api.dto.PositionDto(3, 2), dto.data().get("collisionPosition"));
        assertEquals(new com.alexu.cse223.labyrinth.api.dto.PositionDto(6, 5), dto.data().get("replacementPosition"));
    }

    @Test
    void omitsReplacementWhenGameEndsOrNoLegalCellExists() {
        var dto = new GameDtoAdapter().toEventDto(new EnemyDefeated(0, new Position(2, 3), null));
        assertFalse(dto.data().containsKey("replacementPosition"));
    }
}
