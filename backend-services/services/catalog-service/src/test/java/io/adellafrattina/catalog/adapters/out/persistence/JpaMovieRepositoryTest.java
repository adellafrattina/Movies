package io.adellafrattina.catalog.adapters.out.persistence;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

import org.mockito.Mock;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.Mockito;

import io.adellafrattina.catalog.domain.entities.Movie;
import io.adellafrattina.catalog.domain.entities.Genre;
import io.adellafrattina.catalog.adapters.out.persistence.entities.MovieEntity;
import io.adellafrattina.testutils.Tags;

@ExtendWith(MockitoExtension.class)
@Tag(Tags.CATALOG)
@Tag(Tags.QUICK)
class JpaMovieRepositoryTest {

	@Mock
	private SpringDataMovieRepository jpaRepo;

	@InjectMocks
	private JpaMovieRepository movieRepository;

	@Test
	void saveSucceeds() {

		// SETUP
		final Integer expectedId = 1;
		final Movie movie = new Movie(expectedId, "name", 2000, "director", Genre.ACTION);
		Mockito.when(jpaRepo.save(Mockito.any(MovieEntity.class))).thenReturn(
				new MovieEntity(movie.id(), movie.name(), movie.year(), movie.director(), movie.genre())
		);

		// EXECUTE
		final Integer id = movieRepository.save(movie);

		// VERIFY
		Mockito.verify(jpaRepo).save(Mockito.any(MovieEntity.class));
		assertThat(id).isEqualTo(expectedId);
	}

	@Test
	void deleteSucceeds() {

		// SETUP
		final Integer id = 1;
		final Movie expectedMovie = new Movie(id, "name", 2000, "director", Genre.ACTION);
		Mockito.when(jpaRepo.findById(id)).thenReturn(Optional.of(new MovieEntity(
				expectedMovie.id(), expectedMovie.name(), expectedMovie.year(), expectedMovie.director(), expectedMovie.genre()
		)));
		Mockito.doNothing()
				.when(jpaRepo)
				.delete(Mockito.any(MovieEntity.class));

		// EXECUTE
		final Optional<Movie> movie = movieRepository.delete(id);

		// VERIFY
		Mockito.verify(jpaRepo).findById(id);
		Mockito.verify(jpaRepo).delete(Mockito.any(MovieEntity.class));
		assertThat(movie).isPresent();
		assertThat(movie.get().isEqualTo(expectedMovie)).isTrue();
	}

	@Test
	void deleteDoesNotHappen() {

		// SETUP
		final Integer id = 1;
		Mockito.when(jpaRepo.findById(id)).thenReturn(Optional.empty());

		// EXECUTE
		final Optional<Movie> movie = movieRepository.delete(id);

		// VERIFY
		Mockito.verify(jpaRepo).findById(id);
		Mockito.verify(jpaRepo, Mockito.never()).delete(Mockito.any(MovieEntity.class));
		assertThat(movie).isNotPresent();
	}

	@Test
	void findByIdSucceeds() {

		// SETUP
		final Integer id = 1;
		final Movie expectedMovie = new Movie(id, "name", 2000, "director", Genre.ACTION);
		Mockito.when(jpaRepo.findById(id)).thenReturn(Optional.of(new MovieEntity(
				expectedMovie.id(), expectedMovie.name(), expectedMovie.year(), expectedMovie.director(), expectedMovie.genre()
		)));

		// EXECUTE
		Optional<Movie> movie = movieRepository.findById(id);

		// VERIFY
		Mockito.verify(jpaRepo).findById(id);
		assertThat(movie).isPresent();
		assertThat(movie.get().isEqualTo(expectedMovie)).isTrue();
	}

	@Test
	void findByIdFails() {

		// SETUP
		final Integer id = 1;
		Mockito.when(jpaRepo.findById(id)).thenReturn(Optional.empty());

		// EXECUTE
		Optional<Movie> movie = movieRepository.findById(id);

		// VERIFY
		Mockito.verify(jpaRepo).findById(id);
		assertThat(movie).isNotPresent();
	}

	@Test
	void findByNameSucceeds() {

		// SETUP
		final String name = "name";
		final Movie expectedMovie = new Movie(1, name, 2000, "director", Genre.ACTION);
		Mockito.when(jpaRepo.findByName(name)).thenReturn(List.of(new MovieEntity(
				expectedMovie.id(), expectedMovie.name(), expectedMovie.year(), expectedMovie.director(), expectedMovie.genre()
		)));

		// EXECUTE
		List<Movie> movies = movieRepository.findByName(name);

		// VERIFY
		Mockito.verify(jpaRepo).findByName(name);
		assertThat(movies).isNotEmpty();
		assertThat(movies.get(0).isEqualTo(expectedMovie)).isTrue();
	}

	@Test
	void findByNameFails() {

		// SETUP
		final String name = "name";
		Mockito.when(jpaRepo.findByName(name)).thenReturn(List.of());

		// EXECUTE
		List<Movie> movies = movieRepository.findByName(name);

		// VERIFY
		Mockito.verify(jpaRepo).findByName(name);
		assertThat(movies).isEmpty();
	}

	@Test
	void findByYearSucceeds() {

		// SETUP
		final int year = 2000;
		final Movie expectedMovie = new Movie(1, "name", year, "director", Genre.ACTION);
		Mockito.when(jpaRepo.findByYear(year)).thenReturn(List.of(new MovieEntity(
				expectedMovie.id(), expectedMovie.name(), expectedMovie.year(), expectedMovie.director(), expectedMovie.genre()
		)));

		// EXECUTE
		List<Movie> movies = movieRepository.findByYear(year);

		// VERIFY
		Mockito.verify(jpaRepo).findByYear(year);
		assertThat(movies).isNotEmpty();
		assertThat(movies.get(0).isEqualTo(expectedMovie)).isTrue();
	}

	@Test
	void findByYearFails() {

		// SETUP
		final int year = 2000;
		Mockito.when(jpaRepo.findByYear(year)).thenReturn(List.of());

		// EXECUTE
		List<Movie> movies = movieRepository.findByYear(year);

		// VERIFY
		Mockito.verify(jpaRepo).findByYear(year);
		assertThat(movies).isEmpty();
	}

	@Test
	void findByDirectorSucceeds() {

		// SETUP
		final String director = "director";
		final Movie expectedMovie = new Movie(1, "name", 2000, director, Genre.ACTION);
		Mockito.when(jpaRepo.findByDirector(director)).thenReturn(List.of(new MovieEntity(
				expectedMovie.id(), expectedMovie.name(), expectedMovie.year(), expectedMovie.director(), expectedMovie.genre()
		)));

		// EXECUTE
		List<Movie> movies = movieRepository.findByDirector(director);

		// VERIFY
		Mockito.verify(jpaRepo).findByDirector(director);
		assertThat(movies).isNotEmpty();
		assertThat(movies.get(0).isEqualTo(expectedMovie)).isTrue();
	}

	@Test
	void findByDirectorFails() {

		// SETUP
		final String director = "director";
		Mockito.when(jpaRepo.findByDirector(director)).thenReturn(List.of());

		// EXECUTE
		List<Movie> movies = movieRepository.findByDirector(director);

		// VERIFY
		Mockito.verify(jpaRepo).findByDirector(director);
		assertThat(movies).isEmpty();
	}

	@Test
	void findByGenreSucceeds() {

		// SETUP
		final Genre genre = Genre.ACTION;
		final Movie expectedMovie = new Movie(1, "name", 2000, "director", genre);
		Mockito.when(jpaRepo.findByGenre(genre)).thenReturn(List.of(new MovieEntity(
				expectedMovie.id(), expectedMovie.name(), expectedMovie.year(), expectedMovie.director(), expectedMovie.genre()
		)));

		// EXECUTE
		List<Movie> movies = movieRepository.findByGenre(genre);

		// VERIFY
		Mockito.verify(jpaRepo).findByGenre(genre);
		assertThat(movies).isNotEmpty();
		assertThat(movies.get(0).isEqualTo(expectedMovie)).isTrue();
	}

	@Test
	void findByGenreFails() {

		// SETUP
		final Genre genre = Genre.ACTION;
		Mockito.when(jpaRepo.findByGenre(genre)).thenReturn(List.of());

		// EXECUTE
		List<Movie> movies = movieRepository.findByGenre(genre);

		// VERIFY
		Mockito.verify(jpaRepo).findByGenre(genre);
		assertThat(movies).isEmpty();
	}
}
