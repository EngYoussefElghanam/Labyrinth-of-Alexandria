package com.alexu.cse223.labyrinth.api.dto;

import java.util.Map;

/** JSON-safe event name and event-specific fields. */
public record GameEventDto(String type, Map<String, Object> data) {}
