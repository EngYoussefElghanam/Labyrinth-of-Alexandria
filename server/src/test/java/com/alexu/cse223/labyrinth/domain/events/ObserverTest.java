package com.alexu.cse223.labyrinth.domain.events;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ObserverTest {
    @Test
    void observerReceivesPublishedTurnEvent() {
        InProcessGameEventPublisher publisher = new InProcessGameEventPublisher();
        List<GameEvent> receivedEvents = new ArrayList<>();
        publisher.subscribe(event -> receivedEvents.add(event));
        TurnCompleted completedTurn = new TurnCompleted(7);
        publisher.publish(completedTurn);
        assertEquals(List.of(completedTurn), receivedEvents);
    }

    @Test
    void twoObserversReceiveLifeLost() {
        InProcessGameEventPublisher publisher = new InProcessGameEventPublisher();
        List<GameEvent> receivedEvents1 = new ArrayList<>();
        List<GameEvent> receivedEvents2 = new ArrayList<>();

        publisher.subscribe(event -> receivedEvents1.add(event));
        publisher.subscribe(event -> receivedEvents2.add(event));

        LifeLost lifeLostEvent = new LifeLost(2);
        publisher.publish(lifeLostEvent);

        assertEquals(List.of(lifeLostEvent), receivedEvents2);
        assertEquals(List.of(lifeLostEvent), receivedEvents1);
    }
}