package io.adellafrattina.auth.adapters.in.rest.dto;

public record LoginRequest(
	String username,
	String password
) {}
