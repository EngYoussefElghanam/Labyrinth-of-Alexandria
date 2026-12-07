package com.alexu.cse223.labyrinth.domain.random;

/** Injectable source of gameplay randomness. */
public interface RandomSource {
    /** Returns a uniform value in [0, 1). */
    double getRandom();

    /** Returns an index in [0, options); options must be positive. */
    int chooseIndex(int options);
}
