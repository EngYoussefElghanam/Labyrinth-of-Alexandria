package com.alexu.cse223.labyrinth.adapter.maze;

import com.alexu.cse223.labyrinth.api.dto.MazeSummaryDto;
import com.alexu.cse223.labyrinth.domain.model.Maze;
import java.util.List;

/**
 * Contract for loading maze definitions and listing available mazes
 * from different underlying representations (such as JSON or legacy text).
 */
public interface MazeSource {

    /**
     * Loads and validates a maze by its identifier.
     *
     * @param mazeId non-null, non-blank maze identifier matching the resource name
     * @return constructed and validated {@link Maze} instance
     * @throws IllegalArgumentException if {@code mazeId} is invalid, the resource
     *                                  is missing,
     *                                  or the maze data/reachability violates rules
     * @throws IllegalStateException    if an I/O error occurs while reading the
     *                                  resource
     */
    Maze load(String mazeId);

    /**
     * Lists summary metadata for all available mazes.
     *
     * @return immutable list of {@link MazeSummaryDto} entries
     * @throws IllegalStateException if the catalogue cannot be read or contains
     *                               invalid entries
     */
    List<MazeSummaryDto> listAvailable();
}