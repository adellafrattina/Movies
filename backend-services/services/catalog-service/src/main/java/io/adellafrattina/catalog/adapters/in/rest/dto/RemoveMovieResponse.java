package io.adellafrattina.catalog.adapters.in.rest.dto;

import io.adellafrattina.catalog.domain.entities.Genre;

public record RemoveMovieResponse(String name, int year, String director, Genre genre) {}
