package io.adellafrattina.catalog.domain.ports.out;

import java.util.List;
import java.util.Optional;

import io.adellafrattina.catalog.domain.entities.Genre;
import io.adellafrattina.catalog.domain.entities.Movie;

public interface MovieRepository {

	Integer save(final Movie movie);
	Optional<Movie> delete(final Integer movie);
	Optional<Movie> findById(final Integer id);
	List<Movie> findByName(final String name);
	List<Movie> findByYear(final int year);
	List<Movie> findByDirector(final String director);
	List<Movie> findByGenre(final Genre genre);
}
