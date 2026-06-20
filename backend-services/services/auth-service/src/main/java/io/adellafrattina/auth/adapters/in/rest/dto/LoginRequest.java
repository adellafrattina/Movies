package io.adellafrattina.auth.adapters.in.rest.dto;

public record LoginRequest(
	String username,
	String email,
	String password
) {}
