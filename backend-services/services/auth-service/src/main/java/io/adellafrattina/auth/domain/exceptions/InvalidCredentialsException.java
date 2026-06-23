package io.adellafrattina.auth.domain.exceptions;

public class InvalidCredentialsException extends RuntimeException {

	public InvalidCredentialsException(String message) {

		super(message);
	}

	public InvalidCredentialsException() {

		super("Invalid credentials");
	}
}
