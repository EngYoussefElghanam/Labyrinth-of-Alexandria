package com.alexu.cse223.labyrinth.api.dto;

import java.util.List;

/**
 * JSON maze layout, with each grid row represented by its cell symbols.
 *
 * @param id maze identifier
 * @param width column count
 * @param height row count
 * @param grid row strings using the documented maze symbols
 * @param entrance entrance coordinate
 * @param exits exit coordinates
 * @param portals paired loophole coordinates
 */
public record MazeLayoutDto(
        String id, int width, int height,
        List<String> grid,          // # حائط . أرض E دخول X خروج W بئر P بوابة
        PositionDto entrance,
        List<PositionDto> exits,
        List<PortalDto> portals) {

    /**
     * One directed half of a bidirectional loophole pair.
     *
     * @param from source loophole
     * @param to its paired destination
     */
    public record PortalDto(PositionDto from, PositionDto to) {}
}
