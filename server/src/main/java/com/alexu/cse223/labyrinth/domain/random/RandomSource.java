package com.alexu.cse223.labyrinth.domain.random;

public interface RandomSource {
    double getRandom();

    int chooseIndex(int options);
}
