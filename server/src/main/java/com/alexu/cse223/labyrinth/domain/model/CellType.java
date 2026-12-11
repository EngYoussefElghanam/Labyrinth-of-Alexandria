package com.alexu.cse223.labyrinth.domain.model;

/** Types of cells that can appear in a maze. */
public enum CellType {
    /** Blocks movement. */ WALL,
    /** Allows movement. */ FLOOR,
    /** Starting position for the hero. */ ENTRANCE,
    /** Winning destination. */ EXIT,
    /** Removes one life when entered. */ WELL,
    /** Teleports the hero to its paired cell. */ LOOPHOLE
}
