package io.adellafrattina.auth.adapters.in.rest.dto;

public record LoginResponse(
		String status,
		String username,
		String email,
		String token
) {}
