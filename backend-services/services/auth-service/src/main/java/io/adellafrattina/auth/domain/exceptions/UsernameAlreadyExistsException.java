package io.adellafrattina.auth.domain.exceptions;

public class UsernameAlreadyExistsException extends RuntimeException {

	public UsernameAlreadyExistsException(String message) {

		super(message);
	}

	public UsernameAlreadyExistsException() {}
}
