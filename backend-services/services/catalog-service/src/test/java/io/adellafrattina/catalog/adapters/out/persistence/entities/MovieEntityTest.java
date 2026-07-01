package io.adellafrattina.catalog.adapters.out.persistence.entities;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

import io.adellafrattina.catalog.domain.entities.Movie;
import io.adellafrattina.catalog.domain.entities.Genre;
import io.adellafrattina.testutils.Tags;

@Tag(Tags.CATALOG)
@Tag(Tags.QUICK)
class MovieEntityTest {

	@Test
	void settersInstantiateMovieEntityClassCorrectly() {

		// SETUP
		final String name = "test";
		final int year = 2000;
		final String director = "director";
		final Genre genre = Genre.ACTION;

		// EXECUTE
		MovieEntity entity = new MovieEntity();
		entity.setName(name);
		entity.setYear(year);
		entity.setDirector(director);
		entity.setGenre(genre);

		// VERIFY
		assertThat(entity.getName()).isEqualTo(name);
		assertThat(entity.getYear()).isEqualTo(year);
		assertThat(entity.getDirector()).isEqualTo(director);
		assertThat(entity.getGenre()).isEqualTo(genre);
	}

	@Test
	void fromEntityToDomain() {

		// SETUP
		final MovieEntity entity = new MovieEntity(1, "name", 2000, "director", Genre.ACTION);

		// EXECUTE
		final Movie movie = MovieMapper.toDomain(entity);

		// VERIFY
		assertThat(entity.getName()).isEqualTo(movie.name());
		assertThat(entity.getYear()).isEqualTo(movie.year());
		assertThat(entity.getDirector()).isEqualTo(movie.director());
		assertThat(entity.getGenre()).isEqualTo(movie.genre());
	}

	@Test
	void fromDomainToEntity() {

		// SETUP
		final Movie movie = new Movie(1, "name", 2000, "director", Genre.ACTION);

		// EXECUTE
		final MovieEntity entity = MovieMapper.toEntity(movie);

		// VERIFY
		assertThat(movie.name()).isEqualTo(entity.getName());
		assertThat(movie.year()).isEqualTo(entity.getYear());
		assertThat(movie.director()).isEqualTo(entity.getDirector());
		assertThat(movie.genre()).isEqualTo(entity.getGenre());
	}
}
