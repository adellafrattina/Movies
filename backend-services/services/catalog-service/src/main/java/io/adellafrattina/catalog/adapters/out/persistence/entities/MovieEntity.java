package io.adellafrattina.catalog.adapters.out.persistence.entities;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.Id;
import jakarta.persistence.Enumerated;
import jakarta.persistence.EnumType;

import io.adellafrattina.catalog.domain.entities.Genre;

@Entity
@Table(name = "movies")
public class MovieEntity {

	@Id
	private Integer id;
	private String name;
	private int year;
	private String director;

	@Enumerated(EnumType.STRING)
	private Genre genre;

	public MovieEntity() {}

	public MovieEntity(final Integer id, final String name, final int year, String director, Genre genre) {

		this.id = id;
		this.name = name;
		this.year = year;
		this.director = director;
		this.genre = genre;
	}

	public Integer getId() {

		return id;
	}

	public String getName() {

		return name;
	}

	public int getYear() {

		return year;
	}

	public String getDirector() {

		return director;
	}

	public Genre getGenre() {

		return genre;
	}

	public void setName(final String name) {

		this.name = name;
	}

	public void setYear(int year) {

		this.year = year;
	}

	public void setDirector(String director) {

		this.director = director;
	}

	public void setGenre(Genre genre) {

		this.genre = genre;
	}
}
