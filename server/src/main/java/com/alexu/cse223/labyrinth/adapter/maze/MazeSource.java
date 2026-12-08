package com.alexu.cse223.labyrinth.adapter.maze;

import com.alexu.cse223.labyrinth.api.dto.MazeSummaryDto;
import com.alexu.cse223.labyrinth.domain.model.Maze;
import java.util.List;

public interface MazeSource {
    Maze load(String mazeId);

    List<MazeSummaryDto> listAvailable();
}
