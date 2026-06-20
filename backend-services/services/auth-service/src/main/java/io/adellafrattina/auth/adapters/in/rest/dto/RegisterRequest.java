package io.adellafrattina.auth.adapters.in.rest.dto;

public record RegisterRequest(
	String username,
	String email,
	String password
) {}
