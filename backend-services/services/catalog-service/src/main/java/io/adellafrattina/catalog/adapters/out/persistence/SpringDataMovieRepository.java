package io.adellafrattina.catalog.adapters.out.persistence;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import io.adellafrattina.catalog.adapters.out.persistence.entities.MovieEntity;
import io.adellafrattina.catalog.domain.entities.Genre;

public interface SpringDataMovieRepository extends JpaRepository<MovieEntity, Integer> {

	@Query("""
	SELECT m
	FROM MovieEntity m
	WHERE LOWER(m.name) LIKE LOWER(CONCAT('%', :name, '%'))
	ORDER BY
		CASE
			WHEN LOWER(m.name) = LOWER(:name) THEN 0
			WHEN LOWER(m.name) LIKE LOWER(CONCAT(:name, '%')) THEN 1
			WHEN LOWER(m.name) LIKE LOWER(CONCAT('%', :name, '%')) THEN 2
			ELSE 3
		END,
		LENGTH(m.name)
	""")
	List<MovieEntity> findByName(@Param("name") final String name);

	List<MovieEntity> findByYear(final int year);

	@Query("""
	SELECT m
	FROM MovieEntity m
	WHERE LOWER(m.director) LIKE LOWER(CONCAT('%', :director, '%'))
	ORDER BY
		CASE
			WHEN LOWER(m.director) = LOWER(:director) THEN 0
			WHEN LOWER(m.director) LIKE LOWER(CONCAT(:director, '%')) THEN 1
			WHEN LOWER(m.director) LIKE LOWER(CONCAT('%', :director, '%')) THEN 2
			ELSE 3
		END,
		LENGTH(m.director)
	""")
	List<MovieEntity> findByDirector(@Param("director") final String director);

	List<MovieEntity> findByGenre(final Genre genre);
}
