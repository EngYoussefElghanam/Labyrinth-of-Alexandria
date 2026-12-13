package com.alexu.cse223.labyrinth.api.controller;

import com.alexu.cse223.labyrinth.adapter.dto.GameDtoAdapter;
import com.alexu.cse223.labyrinth.api.dto.MazeLayoutDto;
import com.alexu.cse223.labyrinth.api.dto.MazeSummaryDto;
import com.alexu.cse223.labyrinth.facade.GameFacade;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Read-only HTTP endpoints for maze catalogue entries and layouts. */
@RestController
@RequestMapping("/api/mazes")
public class MazeController {

    private final GameFacade facade;
    private final GameDtoAdapter adapter;

    /**
     * Connects maze read operations to response DTO mapping.
     *
     * @param facade application facade that supplies validated mazes
     * @param adapter mapper for public maze response shapes
     */
    public MazeController(GameFacade facade, GameDtoAdapter adapter) {
        this.facade = facade;
        this.adapter = adapter;
    }

    /**
     * Lists available mazes in catalogue order.
     *
     * @return maze identifiers and dimensions
     */
    @GetMapping
    public List<MazeSummaryDto> listMazes() { // stream
        return facade.listMazes().stream().map(adapter::toMazeDto).toList();
    }
    /**
     * Returns the grid and portal layout for one maze.
     *
     * @param id maze catalogue identifier
     * @return maze dimensions, grid, entrance, exits, and portal pairs
     * @throws com.alexu.cse223.labyrinth.api.error.MazeNotFoundException if the id is unknown
     */
    @GetMapping("/{id}")
    public MazeLayoutDto getMaze(@PathVariable String id) {
    return adapter.toLayoutDto(facade.getMaze(id));
}
}
