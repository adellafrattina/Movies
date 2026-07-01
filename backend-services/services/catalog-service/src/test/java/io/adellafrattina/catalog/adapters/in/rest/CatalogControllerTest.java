package io.adellafrattina.catalog.adapters.in.rest;

import java.util.List;

import io.adellafrattina.catalog.adapters.in.rest.dto.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.mockito.Mock;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.Mockito;

import io.adellafrattina.catalog.domain.ports.in.AddMovieUseCase;
import io.adellafrattina.catalog.domain.ports.in.RemoveMovieUseCase;
import io.adellafrattina.catalog.domain.ports.in.SearchMovieUseCase;
import io.adellafrattina.catalog.domain.entities.Movie;
import io.adellafrattina.catalog.domain.entities.Genre;
import io.adellafrattina.catalog.domain.exceptions.MovieNotFoundException;
import io.adellafrattina.testutils.Tags;

@ExtendWith(MockitoExtension.class)
@Tag(Tags.CATALOG)
@Tag(Tags.QUICK)
class CatalogControllerTest {

	@Mock
	private AddMovieUseCase addMovieUseCase;

	@Mock
	private RemoveMovieUseCase removeMovieUseCase;

	@Mock
	private SearchMovieUseCase searchMovieUseCase;

	@InjectMocks
	private CatalogController catalogController;

	@Test
	void healthReturnsStatusOk() {

		// EXECUTE
		String response = catalogController.health();

		// VERIFY
		assertThat(response).isEqualTo("{ \"status\": \"ok\" }");
	}

	@Test
	void addSucceeds() {

		// SETUP
		final Integer expectedId = 1;
		final Movie movie = new Movie(expectedId, "name", 2000, "director", Genre.ACTION);
		final AddMovieRequest request = new AddMovieRequest(movie.id(), movie.name(), movie.year(), movie.director(), movie.genre());
		Mockito.when(addMovieUseCase.add(movie)).thenReturn(expectedId);

		// EXECUTE
		final AddMovieResponse response = catalogController.add(request);

		// VERIFY
		Mockito.verify(addMovieUseCase).add(movie);
		assertThat(response.id()).isEqualTo(expectedId);
	}

	@Test
	void removeSucceeds() {

		// SETUP
		final Integer id = 1;
		final Movie expectedMovie = new Movie(id, "name", 2000, "director", Genre.ACTION);
		final RemoveMovieRequest request = new RemoveMovieRequest(id);
		Mockito.when(removeMovieUseCase.remove(id)).thenReturn(expectedMovie);

		// EXECUTE
		final RemoveMovieResponse response = catalogController.remove(request);

		// VERIFY
		Mockito.verify(removeMovieUseCase).remove(id);
		final Movie movie = new Movie(response.id(), response.name(), response.year(), response.director(), response.genre());
		assertThat(movie.isEqualTo(expectedMovie)).isTrue();
	}

	@Test
	void searchByIdSucceeds() {

		// SETUP
		final Integer id = 1;
		final Movie movie = new Movie(id, "name", 2000, "director", Genre.ACTION);
		final SearchMovieRequest request = new SearchMovieRequest("id", "" + id);
		Mockito.when(searchMovieUseCase.searchById(id)).thenReturn(movie);

		// EXECUTE
		SearchMovieResponse response = catalogController.search(request);

		// VERIFY
		Mockito.verify(searchMovieUseCase).searchById(id);
		assertThat(response.movies()).isNotEmpty();
		assertThat(response.movies().get(0).isEqualTo(movie)).isTrue();
	}

	@Test
	@Tag(Tags.EXCEPTION)
	void searchByIdFails() {

		// SETUP
		final Integer id = 1;
		final SearchMovieRequest request = new SearchMovieRequest("id", "" + id);
		Mockito.when(searchMovieUseCase.searchById(id)).thenThrow(new MovieNotFoundException());

		// VERIFY
		assertThatThrownBy(() -> {

			// EXECUTE
			catalogController.search(request);
			Mockito.verify(searchMovieUseCase).searchById(id);

		})
		.isInstanceOf(MovieNotFoundException.class)
		.hasMessage("Movie not found");
	}

	@Test
	void searchByNameSucceeds() {

		// SETUP
		final String name = "name";
		final Movie movie = new Movie(1, name, 2000, "director", Genre.ACTION);
		final SearchMovieRequest request = new SearchMovieRequest("name", name);
		Mockito.when(searchMovieUseCase.searchByName(name)).thenReturn(List.of(movie));

		// EXECUTE
		SearchMovieResponse response = catalogController.search(request);

		// VERIFY
		Mockito.verify(searchMovieUseCase).searchByName(name);
		assertThat(response.movies()).isNotEmpty();
		assertThat(response.movies().get(0).isEqualTo(movie)).isTrue();
	}

	@Test
	@Tag(Tags.EXCEPTION)
	void searchByNameFails() {

		// SETUP
		final String name = "name";
		final SearchMovieRequest request = new SearchMovieRequest("name", name);
		Mockito.when(searchMovieUseCase.searchByName(name)).thenThrow(new MovieNotFoundException("No movies were found"));

		// EXECUTE
		assertThatThrownBy(() -> {

			// VERIFY
			catalogController.search(request);
			Mockito.verify(searchMovieUseCase).searchByName(name);

		})
		.isInstanceOf(MovieNotFoundException.class)
		.hasMessage("No movies were found");
	}

	@Test
	void searchByYearSucceeds() {

		// SETUP
		final int year = 2000;
		final Movie movie = new Movie(1, "name", year, "director", Genre.ACTION);
		final SearchMovieRequest request = new SearchMovieRequest("year", "" + year);
		Mockito.when(searchMovieUseCase.searchByYear(year)).thenReturn(List.of(movie));

		// VERIFY
		SearchMovieResponse response = catalogController.search(request);

		// EXECUTE
		Mockito.verify(searchMovieUseCase).searchByYear(year);
		assertThat(response.movies()).isNotEmpty();
		assertThat(response.movies().get(0).isEqualTo(movie)).isTrue();
	}

	@Test
	@Tag(Tags.EXCEPTION)
	void searchByYearFails() {

		// SETUP
		final int year = 2000;
		final SearchMovieRequest request = new SearchMovieRequest("year", "" + year);
		Mockito.when(searchMovieUseCase.searchByYear(year)).thenThrow(new MovieNotFoundException("No movies were found"));

		// VERIFY
		assertThatThrownBy(() -> {

			// EXECUTE
			catalogController.search(request);
			Mockito.verify(searchMovieUseCase).searchByYear(year);

		})
		.isInstanceOf(MovieNotFoundException.class)
		.hasMessage("No movies were found");
	}

	@Test
	void searchByDirectorSucceeds() {

		// SETUP
		final String director = "director";
		final Movie movie = new Movie(1, "name", 2000, director, Genre.ACTION);
		final SearchMovieRequest request = new SearchMovieRequest("director", director);
		Mockito.when(searchMovieUseCase.searchByDirector(director)).thenReturn(List.of(movie));

		// EXECUTE
		SearchMovieResponse response = catalogController.search(request);

		// VERIFY
		Mockito.verify(searchMovieUseCase).searchByDirector(director);
		assertThat(response.movies()).isNotEmpty();
		assertThat(response.movies().get(0).isEqualTo(movie)).isTrue();
	}

	@Test
	@Tag(Tags.EXCEPTION)
	void searchByDirectorFails() {

		// SETUP
		final String director = "director";
		final SearchMovieRequest request = new SearchMovieRequest("director", director);
		Mockito.when(searchMovieUseCase.searchByDirector(director)).thenThrow(new MovieNotFoundException("No movies were found"));

		// VERIFY
		assertThatThrownBy(() -> {

			// EXECUTE
			catalogController.search(request);
			Mockito.verify(searchMovieUseCase).searchByDirector(director);

		})
		.isInstanceOf(MovieNotFoundException.class)
		.hasMessage("No movies were found");
	}

	@Test
	void searchByGenreSucceeds() {

		// SETUP
		final Genre genre = Genre.ACTION;
		final Movie movie = new Movie(1, "name", 2000, "director", genre);
		final SearchMovieRequest request = new SearchMovieRequest("genre", "" + genre);
		Mockito.when(searchMovieUseCase.searchByGenre(genre)).thenReturn(List.of(movie));

		// EXECUTE
		SearchMovieResponse response = catalogController.search(request);

		// VERIFY
		Mockito.verify(searchMovieUseCase).searchByGenre(genre);
		assertThat(response.movies()).isNotEmpty();
		assertThat(response.movies().get(0).isEqualTo(movie)).isTrue();
	}

	@Test
	@Tag(Tags.EXCEPTION)
	void searchByGenreFails() {

		// SETUP
		final Genre genre = Genre.ACTION;
		final SearchMovieRequest request = new SearchMovieRequest("genre", "" + genre);
		Mockito.when(searchMovieUseCase.searchByGenre(genre)).thenThrow(new MovieNotFoundException("No movies were found"));

		// VERIFY
		assertThatThrownBy(() -> {

			// EXECUTE
			catalogController.search(request);
			Mockito.verify(searchMovieUseCase).searchByGenre(genre);

		})
		.isInstanceOf(MovieNotFoundException.class)
		.hasMessage("No movies were found");
	}

	@Test
	@Tag(Tags.EXCEPTION)
	void searchByIsInvalid() {

		// SETUP
		final SearchMovieRequest request = new SearchMovieRequest("test", "test");

		// VERIFY
		assertThatThrownBy(() -> {

			catalogController.search(request);

		})
		.isInstanceOf(ResponseStatusException.class)
		.hasMessage(HttpStatus.BAD_REQUEST + " \"" + "'" + request.by() + "' is not a valid value (possible values are: [id, name, year, director, genre])\"");
	}
}
