package io.adellafrattina.catalog.domain.ports.in;

import io.adellafrattina.catalog.domain.entities.Movie;

public interface AddMovieUseCase {

	void add(Movie movie);
}
