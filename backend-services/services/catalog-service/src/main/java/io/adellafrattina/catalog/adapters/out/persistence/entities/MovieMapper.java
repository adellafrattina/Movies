package io.adellafrattina.catalog.adapters.out.persistence.entities;

import io.adellafrattina.catalog.domain.entities.Movie;

public class MovieMapper {

	public static MovieEntity toEntity(final Movie movie) {

		return new MovieEntity(
				movie.id(),
				movie.name(),
				movie.year(),
				movie.director(),
				movie.genre()
		);
	}

	public static Movie toDomain(final MovieEntity entity) {

		return new Movie(
				entity.getId(),
				entity.getName(),
				entity.getYear(),
				entity.getDirector(),
				entity.getGenre()
		);
	}
}
