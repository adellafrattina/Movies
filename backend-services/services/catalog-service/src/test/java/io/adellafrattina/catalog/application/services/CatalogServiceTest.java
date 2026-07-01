package io.adellafrattina.catalog.application.services;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.mockito.Mock;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.Mockito;

import io.adellafrattina.catalog.domain.ports.out.MovieRepository;
import io.adellafrattina.catalog.domain.entities.Movie;
import io.adellafrattina.catalog.domain.entities.Genre;
import io.adellafrattina.catalog.domain.exceptions.MovieNotFoundException;
import io.adellafrattina.testutils.Tags;

@ExtendWith(MockitoExtension.class)
@Tag(Tags.CATALOG)
@Tag(Tags.QUICK)
@Tag("service")
class CatalogServiceTest {

	@Mock
	private MovieRepository movieRepository;

	@InjectMocks
	private CatalogService catalogService;

	@Test
	void addSucceeds() {

		// SETUP
		final Integer expectedId = 1;
		final Movie movie = new Movie(expectedId, "name", 2000, "director", Genre.ACTION);
		Mockito.when(movieRepository.save(movie)).thenReturn(expectedId);

		// EXECUTE
		final Integer id = catalogService.add(movie);

		// VERIFY
		Mockito.verify(movieRepository).save(movie);
		assertThat(id).isEqualTo(expectedId);
	}

	@Test
	void removeSucceeds() {

		// SETUP
		final Integer id = 1;
		final Movie expectedMovie = new Movie(id, "name", 2000, "director", Genre.ACTION);
		Mockito.when(movieRepository.delete(id)).thenReturn(Optional.of(expectedMovie));

		// EXECUTE
		final Movie movie = catalogService.remove(id);

		// VERIFY
		Mockito.verify(movieRepository).delete(id);
		assertThat(movie.isEqualTo(expectedMovie)).isTrue();
	}

	@Test
	void searchByIdSucceeds() {

		// SETUP
		final Integer id = 1;
		final Movie expectedMovie = new Movie(id, "name", 2000, "director", Genre.ACTION);
		Mockito.when(movieRepository.findById(id)).thenReturn(Optional.of(expectedMovie));

		// EXECUTE
		Movie movie = catalogService.searchById(id);

		// VERIFY
		Mockito.verify(movieRepository).findById(id);
		assertThat(movie.isEqualTo(expectedMovie)).isTrue();
	}

	@Test
	@Tag(Tags.EXCEPTION)
	void searchByIdFails() {

		// SETUP
		final Integer id = 1;
		Mockito.when(movieRepository.findById(id)).thenReturn(Optional.empty());

		// EXECUTE
		assertThatThrownBy(() -> {

			// VERIFY
			catalogService.searchById(id);
			Mockito.verify(movieRepository).findById(id);

		})
		.isInstanceOf(MovieNotFoundException.class)
		.hasMessage("Movie not found");
	}

	@Test
	void searchByNameSucceeds() {

		// SETUP
		final String name = "name";
		final Movie expectedMovie = new Movie(1, "name", 2000, "director", Genre.ACTION);
		Mockito.when(movieRepository.findByName(name)).thenReturn(List.of(expectedMovie));

		// EXECUTE
		List<Movie> movies = catalogService.searchByName(name);

		// VERIFY
		Mockito.verify(movieRepository).findByName(name);
		assertThat(movies.get(0).isEqualTo(expectedMovie)).isTrue();
	}

	@Test
	@Tag(Tags.EXCEPTION)
	void searchByNameFails() {

		// SETUP
		final String name = "name";
		Mockito.when(movieRepository.findByName(name)).thenReturn(List.of());

		// EXECUTE
		assertThatThrownBy(() -> {

			// VERIFY
			catalogService.searchByName(name);
			Mockito.verify(movieRepository).findByName(name);

		})
		.isInstanceOf(MovieNotFoundException.class)
		.hasMessage("No movies were found by the specified name");
	}

	@Test
	void searchByYearSucceeds() {

		// SETUP
		final int year = 2000;
		final Movie expectedMovie = new Movie(1, "name", year, "director", Genre.ACTION);
		Mockito.when(movieRepository.findByYear(year)).thenReturn(List.of(expectedMovie));

		// EXECUTE
		List<Movie> movies = catalogService.searchByYear(year);

		// VERIFY
		Mockito.verify(movieRepository).findByYear(year);
		assertThat(movies.get(0).isEqualTo(expectedMovie)).isTrue();
	}

	@Test
	@Tag(Tags.EXCEPTION)
	void searchByYearFails() {

		// SETUP
		final int year = 2000;
		Mockito.when(movieRepository.findByYear(year)).thenReturn(List.of());

		// EXECUTE
		assertThatThrownBy(() -> {

			// VERIFY
			catalogService.searchByYear(year);
			Mockito.verify(movieRepository).findByYear(year);

		})
		.isInstanceOf(MovieNotFoundException.class)
		.hasMessage("No movies were found by the specified year");
	}

	@Test
	void searchByDirectorSucceeds() {

		// SETUP
		final String director = "director";
		final Movie expectedMovie = new Movie(1, "name", 2000, director, Genre.ACTION);
		Mockito.when(movieRepository.findByDirector(director)).thenReturn(List.of(expectedMovie));

		// EXECUTE
		List<Movie> movies = catalogService.searchByDirector(director);

		// VERIFY
		Mockito.verify(movieRepository).findByDirector(director);
		assertThat(movies.get(0).isEqualTo(expectedMovie)).isTrue();
	}

	@Test
	@Tag(Tags.EXCEPTION)
	void searchByDirectorFails() {

		// SETUP
		final String director = "director";
		Mockito.when(movieRepository.findByDirector(director)).thenReturn(List.of());

		// EXECUTE
		assertThatThrownBy(() -> {

			// VERIFY
			catalogService.searchByDirector(director);
			Mockito.verify(movieRepository).findByDirector(director);

		})
		.isInstanceOf(MovieNotFoundException.class)
		.hasMessage("No movies were found by the specified director");
	}

	@Test
	void searchByGenreSucceeds() {

		// SETUP
		final Genre genre = Genre.ACTION;
		final Movie expectedMovie = new Movie(1, "name", 2000, "director", genre);
		Mockito.when(movieRepository.findByGenre(genre)).thenReturn(List.of(expectedMovie));

		// EXECUTE
		List<Movie> movies = catalogService.searchByGenre(genre);

		// VERIFY
		Mockito.verify(movieRepository).findByGenre(genre);
		assertThat(movies.get(0).isEqualTo(expectedMovie)).isTrue();
	}

	@Test
	@Tag(Tags.EXCEPTION)
	void searchByGenreFails() {

		// SETUP
		final Genre genre = Genre.ACTION;
		Mockito.when(movieRepository.findByGenre(genre)).thenReturn(List.of());

		// EXECUTE
		assertThatThrownBy(() -> {

			// VERIFY
			catalogService.searchByGenre(genre);
			Mockito.verify(movieRepository).findByGenre(genre);

		})
		.isInstanceOf(MovieNotFoundException.class)
		.hasMessage("No movies were found by the specified genre");
	}
}
