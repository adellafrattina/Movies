package io.adellafrattina.catalog.application.services;

import java.util.List;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.test.context.jdbc.Sql;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.postgresql.PostgreSQLContainer;

import io.adellafrattina.catalog.domain.entities.Movie;
import io.adellafrattina.catalog.domain.entities.Genre;
import io.adellafrattina.catalog.domain.exceptions.MovieNotFoundException;
import io.adellafrattina.testutils.Tags;

@SpringBootTest
@Sql("/drop-movies-data.sql")
@Tag(Tags.CATALOG)
@Tag("service")
@Tag(Tags.SLOW)
class CatalogServiceIntegrationTest {

	@Container
	@ServiceConnection
	private final static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:16")
			.withDatabaseName("catalog_db")
			.withUsername("postgres")
			.withPassword("postgres");

	@Autowired
	private CatalogService catalogService;

	@Test
	void addSuccessful() {

		// SETUP
		final Movie expectedMovie = new Movie(1, "name", 2000, "director", Genre.ACTION);

		// EXECUTE
		final Integer id = catalogService.add(expectedMovie);

		// VERIFY
		final Movie movie = catalogService.remove(id);
		assertThat(id).isNotNull();
		assertThat(movie.isEqualTo(expectedMovie)).isTrue();
	}

	@Test
	void removeSuccessful() {

		// SETUP
		final Movie expectedMovie = new Movie(1, "name", 2000, "director", Genre.ACTION);
		final Integer id = catalogService.add(expectedMovie);

		// EXECUTE
		final Movie movie = catalogService.remove(id);

		// VERIFY
		assertThat(id).isNotNull();
		assertThat(movie.isEqualTo(expectedMovie)).isTrue();
	}

	@Test
	void searchByIdSuccessful() {

		// SETUP
		final Movie expectedMovie = new Movie(1, "name", 2000, "director", Genre.ACTION);
		final Integer id = catalogService.add(expectedMovie);

		// EXECUTE
		final Movie movie = catalogService.searchById(id);

		// VERIFY
		assertThat(id).isNotNull();
		assertThat(movie.isEqualTo(expectedMovie)).isTrue();
	}

	@Test
	@Tag(Tags.EXCEPTION)
	void searchByIdFailsForMovieNotFoundException() {

		// SETUP
		final Integer id = 1;

		// VERIFY
		assertThatThrownBy(() -> {

			// EXECUTE
			catalogService.searchById(id);

		})
				.isInstanceOf(MovieNotFoundException.class)
				.hasMessage("Movie not found");
	}

	@ParameterizedTest
	@ValueSource(strings = {
			"name",
			"nam",
			"am",
			"na",
			"of",
			"this",
			"s",
			"mov",
			"movie",
			"the",
			"th"
	})
	void searchByNameSuccessful(final String searchedName) {

		// SETUP
		final Movie expectedMovie = new Movie(1, "this is the name of the movie", 2000, "director", Genre.ACTION);
		catalogService.add(expectedMovie);

		// EXECUTE
		final List<Movie> movies = catalogService.searchByName(searchedName);

		// VERIFY
		assertThat(movies).isNotEmpty();
		assertThat(movies.get(0).isEqualTo(expectedMovie));
	}

	@Test
	void searchByNameSuccessfulCorrectOrder() {

		// SETUP
		final String searchedName = "name";
		final Movie expectedMovie1 = new Movie(1, "name", 2000, "director", Genre.ACTION);
		catalogService.add(expectedMovie1);
		final Movie expectedMovie2 = new Movie(2, "name of", 2001, "director", Genre.ACTION);
		catalogService.add(expectedMovie2);
		final Movie expectedMovie3 = new Movie(3, "name of the", 2002, "director", Genre.ACTION);
		catalogService.add(expectedMovie3);
		final Movie expectedMovie4 = new Movie(4, "name of the movie", 2003, "director", Genre.ACTION);
		catalogService.add(expectedMovie4);

		// EXECUTE
		final List<Movie> movies = catalogService.searchByName(searchedName);

		// VERIFY
		assertThat(movies)
				.satisfiesExactly(
						m -> assertThat(m).isEqualTo(expectedMovie1),
						m -> assertThat(m).isEqualTo(expectedMovie2),
						m -> assertThat(m).isEqualTo(expectedMovie3),
						m -> assertThat(m).isEqualTo(expectedMovie4)
				);
	}

	@Test
	@Tag(Tags.EXCEPTION)
	void searchByNameFailsForMovieNotFoundException() {

		// SETUP
		final String name = "name";

		// VERIFY
		assertThatThrownBy(() -> {

			// EXECUTE
			catalogService.searchByName(name);

		})
		.isInstanceOf(MovieNotFoundException.class)
		.hasMessage("No movies were found by the specified name");
	}

	@Test
	void searchByYearSuccessful() {

		// SETUP
		final int year = 2000;
		final Movie expectedMovie = new Movie(1, "name", year, "director", Genre.ACTION);
		catalogService.add(expectedMovie);

		// EXECUTE
		final List<Movie> movies = catalogService.searchByYear(year);

		// VERIFY
		assertThat(movies).isNotEmpty();
		assertThat(movies.get(0).isEqualTo(expectedMovie)).isTrue();
	}

	@Test
	@Tag(Tags.EXCEPTION)
	void searchByYearFailsForMovieNotFoundException() {

		// SETUP
		final int year = 2000;

		// VERIFY
		assertThatThrownBy(() -> {

			// EXECUTE
			catalogService.searchByYear(year);

		})
		.isInstanceOf(MovieNotFoundException.class)
		.hasMessage("No movies were found by the specified year");
	}

	@ParameterizedTest
	@ValueSource(strings = {
			"director",
			"dir",
			"ector",
			"the director",
			"of",
			"the",
			"movie",
			"th"
	})
	void searchByDirectorSuccessful(final String searchedDirector) {

		// SETUP
		final Movie expectedMovie = new Movie(1, "name", 2000, "the director of the movie", Genre.ACTION);
		catalogService.add(expectedMovie);

		// EXECUTE
		final List<Movie> movies = catalogService.searchByDirector(searchedDirector);

		// VERIFY
		assertThat(movies).isNotEmpty();
		assertThat(movies.get(0).isEqualTo(expectedMovie));
	}

	@Test
	void searchByDirectorSuccessfulCorrectOrder() {

		// SETUP
		final String searchedDirector = "director";
		final Movie expectedMovie1 = new Movie(1, "name", 2000, "director", Genre.ACTION);
		catalogService.add(expectedMovie1);
		final Movie expectedMovie2 = new Movie(2, "name", 2001, "director of", Genre.ACTION);
		catalogService.add(expectedMovie2);
		final Movie expectedMovie3 = new Movie(3, "name", 2002, "director of the", Genre.ACTION);
		catalogService.add(expectedMovie3);
		final Movie expectedMovie4 = new Movie(4, "name", 2003, "director of the movie", Genre.ACTION);
		catalogService.add(expectedMovie4);

		// EXECUTE
		final List<Movie> movies = catalogService.searchByDirector(searchedDirector);

		// VERIFY
		assertThat(movies)
				.satisfiesExactly(
						m -> assertThat(m).isEqualTo(expectedMovie1),
						m -> assertThat(m).isEqualTo(expectedMovie2),
						m -> assertThat(m).isEqualTo(expectedMovie3),
						m -> assertThat(m).isEqualTo(expectedMovie4)
				);
	}

	@Test
	@Tag(Tags.EXCEPTION)
	void searchByDirectorFailsForMovieNotFoundException() {

		// SETUP
		final String director = "director";

		// VERIFY
		assertThatThrownBy(() -> {

			// EXECUTE
			catalogService.searchByDirector(director);

		})
		.isInstanceOf(MovieNotFoundException.class)
		.hasMessage("No movies were found by the specified director");
	}

	@Test
	void searchByGenreSuccessful() {

		// SETUP
		final Genre genre = Genre.ACTION;
		final Movie expectedMovie = new Movie(1, "name", 2000, "director", genre);
		catalogService.add(expectedMovie);

		// EXECUTE
		final List<Movie> movies = catalogService.searchByGenre(genre);

		// VERIFY
		assertThat(movies).isNotEmpty();
		assertThat(movies.get(0).isEqualTo(expectedMovie)).isTrue();
	}

	@Test
	@Tag(Tags.EXCEPTION)
	void searchByGenreFailsForMovieNotFoundException() {

		// SETUP
		final Genre genre = Genre.ACTION;

		// VERIFY
		assertThatThrownBy(() -> {

			// EXECUTE
			catalogService.searchByGenre(genre);

		})
		.isInstanceOf(MovieNotFoundException.class)
		.hasMessage("No movies were found by the specified genre");
	}
}
