package com.alexu.cse223.labyrinth.domain.events;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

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

    @Test
    void everyEventTypeReachesObserverInOrder() {
        var p = new com.alexu.cse223.labyrinth.domain.model.Position(1, 1);
        var q = new com.alexu.cse223.labyrinth.domain.model.Position(1, 2);
        List<GameEvent> expected = List.of(
                new HeroMoved(p, q),
                new LifeLost(2),
                new GemCollected(3, 1),
                new TeleportedThroughLoophole(p, q),
                new GemSpawned(p),
                new GameEnded(com.alexu.cse223.labyrinth.domain.model.GameStatus.WON),
                new TurnCompleted(1));
        InProcessGameEventPublisher publisher = new InProcessGameEventPublisher();
        List<GameEvent> actual = new ArrayList<>();
        publisher.subscribe(actual::add);
        expected.forEach(publisher::publish);
        assertEquals(expected, actual);
    }
}
