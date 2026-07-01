package io.adellafrattina.catalog.adapters.out.persistence;

import java.util.List;
import java.util.Optional;

import io.adellafrattina.catalog.adapters.out.persistence.entities.MovieEntity;
import org.springframework.stereotype.Repository;

import io.adellafrattina.catalog.domain.entities.Genre;
import io.adellafrattina.catalog.domain.entities.Movie;
import io.adellafrattina.catalog.adapters.out.persistence.entities.MovieMapper;
import io.adellafrattina.catalog.domain.ports.out.MovieRepository;

@Repository
public class JpaMovieRepository implements MovieRepository {

	private final SpringDataMovieRepository jpaRepo;

	public JpaMovieRepository(final SpringDataMovieRepository jpaRepo) {

		this.jpaRepo = jpaRepo;
	}

	@Override
	public Integer save(final Movie movie) {

		final MovieEntity entity = jpaRepo.save(MovieMapper.toEntity(movie));
		return entity.getId();
	}

	@Override
	public Optional<Movie> delete(final Integer id) {

		final Optional<MovieEntity> entity = jpaRepo.findById(id);
		entity.ifPresent(jpaRepo::delete);
		return entity.map(MovieMapper::toDomain);
	}

	@Override
	public Optional<Movie> findById(final Integer id) {

		return jpaRepo.findById(id).map(MovieMapper::toDomain);
	}

	@Override
	public List<Movie> findByName(final String name) {

		return jpaRepo.findByName(name).stream().map(MovieMapper::toDomain).toList();
	}

	@Override
	public List<Movie> findByYear(final int year) {

		return jpaRepo.findByYear(year).stream().map(MovieMapper::toDomain).toList();
	}

	@Override
	public List<Movie> findByDirector(final String director) {

		return jpaRepo.findByDirector(director).stream().map(MovieMapper::toDomain).toList();
	}

	@Override
	public List<Movie> findByGenre(final Genre genre) {

		return jpaRepo.findByGenre(genre).stream().map(MovieMapper::toDomain).toList();
	}
}
