package com.alexu.cse223.labyrinth.domain.random;

/** Injectable source of gameplay randomness. */
public interface RandomSource {
    /**
     * Returns a uniform value in the half-open interval [0, 1).
     *
     * @return next random value
     */
    double getRandom();

    /**
     * Selects a uniformly distributed index from the available options.
     *
     * @param options positive number of choices
     * @return index in the range [0, options)
     * @throws IllegalArgumentException if options is not positive
     */
    int chooseIndex(int options);
}
