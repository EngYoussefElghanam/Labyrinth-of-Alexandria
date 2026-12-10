package com.alexu.cse223.labyrinth.api.dto;

import java.util.List;

public record MazeLayoutDto(
        String id, int width, int height,
        List<String> grid,          // # حائط . أرض E دخول X خروج W بئر P بوابة
        PositionDto entrance,
        List<PositionDto> exits,
        List<PortalDto> portals) {

    public record PortalDto(PositionDto from, PositionDto to) {}
}