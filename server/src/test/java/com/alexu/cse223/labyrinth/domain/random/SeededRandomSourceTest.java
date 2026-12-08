package com.alexu.cse223.labyrinth.domain.random;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class SeededRandomSourceTest {
    @Test
    void sameSeedReproducesDrawAndIndex() {
        SeededRandomSource original = new SeededRandomSource(191006L);
        SeededRandomSource replay = new SeededRandomSource(191006L);

        double originalDraw = original.getRandom();
        double replayDraw = replay.getRandom();
        int originalIndex = original.chooseIndex(4);
        int replayIndex = replay.chooseIndex(4);
        assertEquals(originalDraw, replayDraw);
        assertEquals(originalIndex, replayIndex);
    }

    @Test
    void oneOptionAlwaysReturnsIndexZero() {
        SeededRandomSource source = new SeededRandomSource(191006);
        int chosenIndex = source.chooseIndex(1);
        assertEquals(0, chosenIndex);
    }
}
