package com.labyrinth.api;

import com.labyrinth.api.dto.ApiDtos.MazeSummaryDto;
import com.labyrinth.application.GameFacade;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/mazes")
public class MazeController {

    private final GameFacade facade;
    private final GameDtoAdapter adapter;

    public MazeController(GameFacade facade, GameDtoAdapter adapter) {
        this.facade = facade;
        this.adapter = adapter;
    }

    /** GET /api/mazes -> 200 List<MazeSummaryDto> */
    @GetMapping
    public List<MazeSummaryDto> listMazes() {
        return facade.listMazes().stream().map(adapter::toMazeDto).toList();
    }
}
