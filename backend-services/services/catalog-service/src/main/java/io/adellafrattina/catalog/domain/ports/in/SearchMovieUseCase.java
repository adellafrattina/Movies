package io.adellafrattina.catalog.domain.ports.in;

import java.util.List;

import io.adellafrattina.catalog.domain.entities.Movie;
import io.adellafrattina.catalog.domain.entities.Genre;

public interface SearchMovieUseCase {

	Movie searchById(final Integer id);
	List<Movie> searchByName(final String name);
	List<Movie> searchByYear(final int year);
	List<Movie> searchByDirector(final String director);
	List<Movie> searchByGenre(final Genre genre);
}
