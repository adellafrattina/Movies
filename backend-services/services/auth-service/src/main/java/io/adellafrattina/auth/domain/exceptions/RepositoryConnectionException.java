package io.adellafrattina.auth.domain.exceptions;

public class RepositoryConnectionException extends RuntimeException {

	public RepositoryConnectionException(String message) {

		super(message);
	}

	public RepositoryConnectionException() {}
}
