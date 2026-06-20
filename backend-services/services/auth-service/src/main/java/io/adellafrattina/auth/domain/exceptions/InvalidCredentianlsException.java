package io.adellafrattina.auth.domain.exceptions;

public class InvalidCredentianlsException extends RuntimeException {

	public InvalidCredentianlsException(String message) {

		super(message);
	}

	public InvalidCredentianlsException() {

		super("Invalid credentials");
	}
}
