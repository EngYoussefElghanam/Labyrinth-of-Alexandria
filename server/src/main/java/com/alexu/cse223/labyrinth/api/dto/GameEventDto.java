package com.alexu.cse223.labyrinth.api.dto;

import java.util.Map;

/** JSON-safe event name and event-specific fields. */
/**
 * Serialized domain event included in a move response.
 *
 * @param type event class name
 * @param data event-specific JSON values
 */
public record GameEventDto(String type, Map<String, Object> data) {}
