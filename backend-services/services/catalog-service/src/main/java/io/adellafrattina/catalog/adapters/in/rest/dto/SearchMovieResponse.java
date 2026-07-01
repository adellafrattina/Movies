package io.adellafrattina.catalog.adapters.in.rest.dto;

import java.util.List;

import io.adellafrattina.catalog.domain.entities.Movie;

public record SearchMovieResponse(List<Movie> movies) {}
