package com.alexu.cse223.labyrinth.domain.random;

import java.util.Random;

public class SeededRandomSource implements RandomSource {
    private final Random generator;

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
