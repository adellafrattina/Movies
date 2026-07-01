package io.adellafrattina.catalog.application.services;

import java.util.List;

import org.springframework.stereotype.Service;

import io.adellafrattina.catalog.domain.entities.Movie;
import io.adellafrattina.catalog.domain.entities.Genre;
import io.adellafrattina.catalog.domain.exceptions.MovieNotFoundException;
import io.adellafrattina.catalog.domain.ports.in.AddMovieUseCase;
import io.adellafrattina.catalog.domain.ports.in.RemoveMovieUseCase;
import io.adellafrattina.catalog.domain.ports.in.SearchMovieUseCase;
import io.adellafrattina.catalog.domain.ports.out.MovieRepository;

@Service
public class CatalogService implements AddMovieUseCase, RemoveMovieUseCase, SearchMovieUseCase {

	private final MovieRepository movieRepository;

	public CatalogService(MovieRepository movieRepository) {

		this.movieRepository = movieRepository;
	}

	@Override
	public Integer add(final Movie movie) {

		return movieRepository.save(movie);
	}

	@Override
	public Movie remove(final Integer id) {

		return movieRepository.delete(id).orElseThrow(MovieNotFoundException::new);
	}

	@Override
	public Movie searchById(final Integer id) {

		return movieRepository.findById(id).orElseThrow(MovieNotFoundException::new);
	}

	@Override
	public List<Movie> searchByName(final String name) {

		final List<Movie> movies = movieRepository.findByName(name);
		if (movies.isEmpty())
			throw new MovieNotFoundException("No movies were found by the specified name");
		return movies;
	}

	@Override
	public List<Movie> searchByYear(final int year) {

		final List<Movie> movies = movieRepository.findByYear(year);
		if (movies.isEmpty())
			throw new MovieNotFoundException("No movies were found by the specified year");
		return movies;
	}

	@Override
	public List<Movie> searchByDirector(final String director) {

		final List<Movie> movies = movieRepository.findByDirector(director);
		if (movies.isEmpty())
			throw new MovieNotFoundException("No movies were found by the specified director");
		return movies;
	}

	@Override
	public List<Movie> searchByGenre(final Genre genre) {

		final List<Movie> movies = movieRepository.findByGenre(genre);
		if (movies.isEmpty())
			throw new MovieNotFoundException("No movies were found by the specified genre");
		return movies;
	}
}
