package com.alexu.cse223.labyrinth.repository;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class GameRegistryTest {
    @Test
    void returnsOneControlledThreadSafeRegistryInstance() {
        assertSame(GameRegistry.getInstance(), GameRegistry.getInstance());
        assertInstanceOf(java.util.concurrent.ConcurrentHashMap.class, GameRegistry.getInstance().getSessions());
        assertInstanceOf(java.util.concurrent.ConcurrentHashMap.class, GameRegistry.getInstance().getMazes());
    }
}
