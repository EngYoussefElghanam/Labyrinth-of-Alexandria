package com.alexu.cse223.labyrinth.adapter.hud;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import com.alexu.cse223.labyrinth.domain.events.GemCollected;
import com.alexu.cse223.labyrinth.domain.events.InProcessGameEventPublisher;
import com.alexu.cse223.labyrinth.domain.events.LifeLost;
import com.alexu.cse223.labyrinth.domain.events.TurnCompleted;

class HudProjectorTest {
    @Test
    void connectPublisherToProjector() {
        InProcessGameEventPublisher publisher = new InProcessGameEventPublisher();
        HudProjector projector = new HudProjector(3);
        publisher.subscribe(projector);
        LifeLost event = new LifeLost(2);
        publisher.publish(event);
        assertEquals(projector.getRemainingLives(), 2);
        GemCollected event2 = new GemCollected(3, 1);
        publisher.publish(event2);
        assertEquals(projector.getRemainingLives(), 3);
        assertEquals(projector.getTotalGemsCollected(), 1);
        TurnCompleted event3 = new TurnCompleted(7);
        publisher.publish(event3);
        assertEquals(projector.getCompletedTurns(), 7);
        HudSnapshot snapshot = projector.snapshot();
        assertEquals(3, snapshot.lives());
        assertEquals(1, snapshot.gemsCollected());
        assertEquals(7, snapshot.turns());
    }
}
