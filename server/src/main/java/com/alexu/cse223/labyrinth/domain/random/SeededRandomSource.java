package com.alexu.cse223.labyrinth.domain.random;

import java.util.Random;

/** Persistent pseudorandom stream for reproducible gameplay. */
public class SeededRandomSource implements RandomSource {
    private final Random generator;

    /**
     * Initializes the stream exactly once with a game seed.
     *
     * @param seed initial value used to create the repeatable sequence
     */
    public SeededRandomSource(long seed) {
        this.generator = new Random(seed);
    }

    /**
     * Draws the next value from the sequence.
     *
     * @return value in the half-open interval [0, 1)
     */
    @Override
    public double getRandom() {
        return generator.nextDouble();
    }

    /**
     * Chooses one index from a positive number of options.
     *
     * @param options number of available choices
     * @return index in the range [0, options)
     * @throws IllegalArgumentException if options is not positive
     */
    @Override
    public int chooseIndex(int options) {
        return generator.nextInt(options);
    }
}
