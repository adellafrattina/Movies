package io.adellafrattina.catalog.domain.entities;

import org.jspecify.annotations.NonNull;

public record Movie(Integer id, String name, int year, String director, Genre genre) {

	@Override
	public @NonNull String toString() {

		return "{" + id + ", " + name + ", " + year + ", " + director + ", " + genre + "}";
	}

	public boolean isEqualTo(@NonNull Movie other) {

		return
				this.id == other.id &&
				this.name.equals(other.name) &&
				this.year == other.year &&
				this.director.equals(other.director) &&
				this.genre.equals(other.genre);
	}
}
