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

@RestController
@RequestMapping("/api/mazes")
public class MazeController {

    private final GameFacade facade;
    private final GameDtoAdapter adapter;

    public MazeController(GameFacade facade, GameDtoAdapter adapter) {
        this.facade = facade;
        this.adapter = adapter;
    }

    @GetMapping
    public List<MazeSummaryDto> listMazes() { // stream
        return facade.listMazes().stream().map(adapter::toMazeDto).toList();
    }
    @GetMapping("/{id}")
public MazeLayoutDto getMaze(@PathVariable String id) {
    return adapter.toLayoutDto(facade.getMaze(id));
}
}
