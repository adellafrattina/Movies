package io.adellafrattina.catalog.domain.entities;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

import io.adellafrattina.testutils.Tags;

@Tag(Tags.CATALOG)
@Tag(Tags.QUICK)
class MovieTest {

	@Test
	void toStringTest() {

		// SETUP
		final Movie movie = new Movie(1, "name", 2000, "director", Genre.ACTION);

		// EXECUTE
		final String str = movie.toString();

		// VERIFY
		assertThat(str).isEqualTo("{" + movie.id() + ", " + movie.name() + ", " + movie.year() + ", " + movie.director() + ", " + movie.genre() + "}");
	}

	@Test
	void movieIsEqualToItself() {

		// SETUP
		final Movie movie = new Movie(1, "name", 2000, "director", Genre.ACTION);

		// EXECUTE + VERIFY
		assertThat(movie.isEqualTo(movie)).isTrue();
	}

	@Test
	void movieIsNotEqualToOther() {

		// SETUP
		final Movie movie1 = new Movie(1, "name1", 2000, "director1", Genre.ACTION);
		final Movie movie2 = new Movie(2, "name2", 2001, "director2", Genre.SCIENCE_FICTION);

		// EXECUTE + VERIFY
		assertThat(movie1.isEqualTo(movie2)).isFalse();
	}

	@Test
	void movieIsNotEqualForId() {

		// SETUP
		final Movie movie1 = new Movie(1, "name", 2000, "director", Genre.ACTION);
		final Movie movie2 = new Movie(2, "name", 2000, "director", Genre.ACTION);

		// EXECUTE + VERIFY
		assertThat(movie1.isEqualTo(movie2)).isFalse();
	}

	@Test
	void movieIsNotEqualForName() {

		// SETUP
		final Movie movie1 = new Movie(1, "name1", 2000, "director", Genre.ACTION);
		final Movie movie2 = new Movie(1, "name2", 2000, "director", Genre.ACTION);

		// EXECUTE + VERIFY
		assertThat(movie1.isEqualTo(movie2)).isFalse();
	}

	@Test
	void movieIsNotEqualForYear() {

		// SETUP
		final Movie movie1 = new Movie(1, "name", 2000, "director", Genre.ACTION);
		final Movie movie2 = new Movie(1, "name", 2001, "director", Genre.ACTION);

		// EXECUTE + VERIFY
		assertThat(movie1.isEqualTo(movie2)).isFalse();
	}

	@Test
	void movieIsNotEqualForDirector() {

		// SETUP
		final Movie movie1 = new Movie(1, "name", 2000, "director1", Genre.ACTION);
		final Movie movie2 = new Movie(1, "name", 2000, "director2", Genre.ACTION);

		// EXECUTE + VERIFY
		assertThat(movie1.isEqualTo(movie2)).isFalse();
	}

	@Test
	void movieIsNotEqualForGenre() {

		// SETUP
		final Movie movie1 = new Movie(1, "name", 2000, "director", Genre.ACTION);
		final Movie movie2 = new Movie(1, "name", 2000, "director", Genre.SCIENCE_FICTION);

		// EXECUTE + VERIFY
		assertThat(movie1.isEqualTo(movie2)).isFalse();
	}
}
