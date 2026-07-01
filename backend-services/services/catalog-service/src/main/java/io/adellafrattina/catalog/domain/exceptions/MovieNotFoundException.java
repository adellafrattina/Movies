package io.adellafrattina.catalog.domain.exceptions;

public class MovieNotFoundException extends RuntimeException {

	public MovieNotFoundException(String message) {

		super(message);
	}

	public MovieNotFoundException() {

		super("Movie not found");
	}
}
