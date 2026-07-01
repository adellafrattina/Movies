package io.adellafrattina.catalog.adapters.out;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.test.context.jdbc.Sql;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.postgresql.PostgreSQLContainer;

import io.adellafrattina.catalog.adapters.out.persistence.JpaMovieRepository;
import io.adellafrattina.catalog.domain.entities.Movie;
import io.adellafrattina.catalog.domain.entities.Genre;
import io.adellafrattina.testutils.Tags;

@SpringBootTest
@Sql("/drop-movies-data.sql")
@Tag(Tags.CATALOG)
@Tag("jpa")
@Tag("repository")
@Tag(Tags.SLOW)
class JpaMRIntegrationTest {

	@Container
	@ServiceConnection
	private final static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:16")
			.withDatabaseName("catalog_db")
			.withUsername("postgres")
			.withPassword("postgres");

	@Autowired
	private JpaMovieRepository movieRepository;

	@Test
	void saveSucceeds() {

		// SETUP
		final Movie expectedMovie = new Movie(1, "name", 2000, "director", Genre.ACTION);

		// EXECUTE
		final Integer id = movieRepository.save(expectedMovie);

		// VERIFY
		final Optional<Movie> movie = movieRepository.delete(id);
		assertThat(movie).isPresent();
		assertThat(movie.get().isEqualTo(expectedMovie)).isTrue();
	}

	@Test
	void deleteSucceeds() {

		// SETUP
		final Movie expectedMovie = new Movie(1, "name", 2000, "director", Genre.ACTION);
		final Integer id = movieRepository.save(expectedMovie);

		// EXECUTE
		final Optional<Movie> movie = movieRepository.delete(id);

		// VERIFY
		assertThat(movie).isPresent();
		assertThat(movie.get().isEqualTo(expectedMovie)).isTrue();
	}

	@Test
	void deleteFails() {

		// SETUP
		final Integer id = 1;

		// EXECUTE
		final Optional<Movie> movie = movieRepository.delete(id);

		// VERIFY
		assertThat(movie).isNotPresent();
	}

	@Test
	void findByIdSucceeds() {

		// SETUP
		final Movie expectedMovie = new Movie(1, "name", 2000, "director", Genre.ACTION);
		final Integer id = movieRepository.save(expectedMovie);

		// EXECUTE
		final Optional<Movie> movie = movieRepository.findById(id);

		// VERIFY
		assertThat(movie).isPresent();
		assertThat(movie.get().isEqualTo(expectedMovie)).isTrue();
	}

	@Test
	@Tag(Tags.EXCEPTION)
	void findByIdFails() {

		// SETUP
		final Integer id = 1;

		// EXECUTE
		final Optional<Movie> movie = movieRepository.findById(id);

		// VERIFY
		assertThat(movie).isNotPresent();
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
	void findByNameSucceeds(final String name) {

		// SETUP
		final Movie expectedMovie = new Movie(1, "this is the name of the movie", 2000, "director", Genre.ACTION);
		movieRepository.save(expectedMovie);

		// EXECUTE
		final List<Movie> movie = movieRepository.findByName(name);

		// VERIFY
		assertThat(movie).isNotEmpty();
		assertThat(movie.get(0).isEqualTo(expectedMovie)).isTrue();
	}

	@Test
	void findByNameSucceedsCorrectOrder() {

		// SETUP
		final String name = "name";
		final Movie expectedMovie1 = new Movie(1, "name", 2000, "director", Genre.ACTION);
		movieRepository.save(expectedMovie1);
		final Movie expectedMovie2 = new Movie(2, "name of", 2001, "director", Genre.ACTION);
		movieRepository.save(expectedMovie2);
		final Movie expectedMovie3 = new Movie(3, "name of the", 2002, "director", Genre.ACTION);
		movieRepository.save(expectedMovie3);
		final Movie expectedMovie4 = new Movie(4, "name of the movie", 2003, "director", Genre.ACTION);
		movieRepository.save(expectedMovie4);

		// EXECUTE
		final List<Movie> movies = movieRepository.findByName(name);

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
	void findByNameFails() {

		// SETUP
		final String name = "name";

		// EXECUTE
		final List<Movie> movie = movieRepository.findByName(name);

		// VERIFY
		assertThat(movie).isEmpty();
	}

	@Test
	void findByYearSucceeds() {

		// SETUP
		final int year = 2000;
		final Movie expectedMovie = new Movie(1, "name", year, "director", Genre.ACTION);
		movieRepository.save(expectedMovie);

		// EXECUTE
		final List<Movie> movie = movieRepository.findByYear(year);

		// VERIFY
		assertThat(movie).isNotEmpty();
		assertThat(movie.get(0).isEqualTo(expectedMovie)).isTrue();
	}

	@Test
	@Tag(Tags.EXCEPTION)
	void findByYearFails() {

		// SETUP
		final int year = 2000;

		// EXECUTE
		final List<Movie> movie = movieRepository.findByYear(year);

		// VERIFY
		assertThat(movie).isEmpty();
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
	void findByDirectorSuccessful(final String director) {

		// SETUP
		final Movie expectedMovie = new Movie(1, "name", 2000, "the director of the movie", Genre.ACTION);
		movieRepository.save(expectedMovie);

		// EXECUTE
		final List<Movie> movies = movieRepository.findByDirector(director);

		// VERIFY
		assertThat(movies).isNotEmpty();
		assertThat(movies.get(0).isEqualTo(expectedMovie));
	}

	@Test
	void findByDirectorSuccessfulCorrectOrder() {

		// SETUP
		final String director = "director";
		final Movie expectedMovie1 = new Movie(1, "name", 2000, "director", Genre.ACTION);
		movieRepository.save(expectedMovie1);
		final Movie expectedMovie2 = new Movie(2, "name", 2001, "director of", Genre.ACTION);
		movieRepository.save(expectedMovie2);
		final Movie expectedMovie3 = new Movie(3, "name", 2002, "director of the", Genre.ACTION);
		movieRepository.save(expectedMovie3);
		final Movie expectedMovie4 = new Movie(4, "name", 2003, "director of the movie", Genre.ACTION);
		movieRepository.save(expectedMovie4);

		// EXECUTE
		final List<Movie> movies = movieRepository.findByDirector(director);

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
	void findByGenreSucceeds() {

		// SETUP
		final Genre genre = Genre.ACTION;
		final Movie expectedMovie = new Movie(1, "name", 2000, "director", genre);
		movieRepository.save(expectedMovie);

		// EXECUTE
		final List<Movie> movie = movieRepository.findByGenre(genre);

		// VERIFY
		assertThat(movie).isNotEmpty();
		assertThat(movie.get(0).isEqualTo(expectedMovie)).isTrue();
	}

	@Test
	@Tag(Tags.EXCEPTION)
	void findByGenreFails() {

		// SETUP
		final Genre genre = Genre.ACTION;

		// EXECUTE
		final List<Movie> movie = movieRepository.findByGenre(genre);

		// VERIFY
		assertThat(movie).isEmpty();
	}
}
