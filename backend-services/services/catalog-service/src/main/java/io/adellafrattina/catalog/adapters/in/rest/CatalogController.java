package io.adellafrattina.catalog.adapters.in.rest;

import java.util.List;

import io.adellafrattina.catalog.adapters.in.rest.dto.*;
import org.jspecify.annotations.NonNull;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.server.ResponseStatusException;

import io.adellafrattina.catalog.domain.ports.in.AddMovieUseCase;
import io.adellafrattina.catalog.domain.ports.in.RemoveMovieUseCase;
import io.adellafrattina.catalog.domain.ports.in.SearchMovieUseCase;
import io.adellafrattina.catalog.domain.entities.Movie;
import io.adellafrattina.catalog.domain.entities.Genre;

@RestController
@RequestMapping("/catalog")
public class CatalogController {

	private final AddMovieUseCase addMovieUseCase;
	private final RemoveMovieUseCase removeMovieUseCase;
	private final SearchMovieUseCase searchMovieUseCase;

	public CatalogController(AddMovieUseCase addMovieUseCase, RemoveMovieUseCase removeMovieUseCase, SearchMovieUseCase searchMovieUseCase) {

		this.addMovieUseCase = addMovieUseCase;
		this.removeMovieUseCase = removeMovieUseCase;
		this.searchMovieUseCase = searchMovieUseCase;
	}

	@GetMapping("/health")
	public String health() {

		return "{ \"status\": \"ok\" }";
	}

	@PostMapping("/add")
	public AddMovieResponse add(@RequestBody @NonNull AddMovieRequest req) {

		final Integer id = addMovieUseCase.add(new Movie(req.name(), req.year(), req.director(), req.genre()));
		return new AddMovieResponse(id);
	}

	@DeleteMapping("/remove")
	public RemoveMovieResponse remove(@RequestBody @NonNull RemoveMovieRequest req) {

		final Movie movie = removeMovieUseCase.remove(req.id());
		return new RemoveMovieResponse(movie.name(), movie.year(), movie.director(), movie.genre());
	}

	@GetMapping("/search")
	public SearchMovieResponse search(@RequestBody @NonNull SearchMovieRequest req) {

		List<Movie> movies = null;
		switch (req.by()) {
			case "id" -> {

				final Integer id = (Integer) req.data();
				movies = List.of(searchMovieUseCase.searchById(id));
			}
			case "name" -> {

				final String name = (String) req.data();
				movies = searchMovieUseCase.searchByName(name);
			}
			case "year" -> {

				final Integer year = (Integer) req.data();
				movies = searchMovieUseCase.searchByYear(year);
			}
			case "director" -> {

				final String director = (String) req.data();
				movies = searchMovieUseCase.searchByDirector(director);
			}
			case "genre" -> {

				final Genre genre = (Genre) req.data();
				movies = searchMovieUseCase.searchByGenre(genre);
			}
			default -> throw new ResponseStatusException(
					HttpStatus.BAD_REQUEST,
					"'" + req.by() + "' is not a valid value (possible values are: [id, name, year, director, genre])"
			);
		}

		return new SearchMovieResponse(movies);
	}
}
