package com.alexu.cse223.labyrinth.facade;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.alexu.cse223.labyrinth.adapter.maze.MazeSource;
import com.alexu.cse223.labyrinth.api.dto.MazeSummaryDto;
import com.alexu.cse223.labyrinth.api.error.GameNotFoundException;
import com.alexu.cse223.labyrinth.domain.strategy.EnemyStrategyRegistry;
import com.alexu.cse223.labyrinth.repository.GameRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.ObjectProvider;

class DefaultGameFacadeTest {
    private final GameRepository repository = mock(GameRepository.class);
    private final MazeSource mazeSource = mock(MazeSource.class);
    private final DefaultGameFacade facade =
            new DefaultGameFacade(repository, mazeSource, mock(ObjectProvider.class), new EnemyStrategyRegistry());

    @Test
    void returnsMazeCatalogueFromSource() {
        List<MazeSummaryDto> mazes = List.of(new MazeSummaryDto("maze-a", 8, 8));
        when(mazeSource.listAvailable()).thenReturn(mazes);
        assertEquals(mazes, facade.listMazes());
    }

    @Test
    void unknownGameIsReportedAsNotFound() {
        UUID id = UUID.randomUUID();
        when(repository.findById(id)).thenReturn(Optional.empty());
        assertThrows(GameNotFoundException.class, () -> facade.getGame(id));
    }
}
