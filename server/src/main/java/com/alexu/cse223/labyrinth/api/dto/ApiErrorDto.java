package com.alexu.cse223.labyrinth.api.dto;

/** Stable, machine-readable API error response. */
public record ApiErrorDto(String code, String message) {}
