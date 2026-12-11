package com.alexu.cse223.labyrinth.api.dto;

/** Stable, machine-readable API error response. */
/**
 * JSON body returned when the API reports an application error.
 *
 * @param code stable machine-readable error identifier
 * @param message explanation suitable for clients
 */
public record ApiErrorDto(String code, String message) {}
