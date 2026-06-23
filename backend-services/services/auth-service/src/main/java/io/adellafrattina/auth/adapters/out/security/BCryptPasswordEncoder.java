package io.adellafrattina.auth.adapters.out.security;

import org.springframework.stereotype.Component;

import io.adellafrattina.auth.domain.ports.out.PasswordEncoder;

@Component
public class BCryptPasswordEncoder implements PasswordEncoder {

	private final org.springframework.security.crypto.password.PasswordEncoder encoder = new org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder();

	@Override
	public String encode(String raw) {

		return encoder.encode(raw);
	}

	@Override
	public boolean matches(String raw, String encoded) {

		return encoder.matches(raw, encoded);
	}
}
