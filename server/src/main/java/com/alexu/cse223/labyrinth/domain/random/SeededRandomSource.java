package com.alexu.cse223.labyrinth.domain.random;

import java.util.Random;

/** Persistent pseudorandom stream for reproducible gameplay. */
public class SeededRandomSource implements RandomSource {
    private final Random generator;

    /** Initializes the stream exactly once with a game seed. */
    public SeededRandomSource(long seed) {
        this.generator = new Random(seed);
    }

    @Override
    public double getRandom() {
        return generator.nextDouble();
    }

    @Override
    public int chooseIndex(int options) {
        return generator.nextInt(options);
    }
}
