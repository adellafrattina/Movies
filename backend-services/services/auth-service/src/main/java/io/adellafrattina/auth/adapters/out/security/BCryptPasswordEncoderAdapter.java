package io.adellafrattina.auth.adapters.out.security;

import org.springframework.stereotype.Component;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import io.adellafrattina.auth.domain.ports.out.PasswordEncoder;

@Component
public class BCryptPasswordEncoderAdapter implements PasswordEncoder {

	private final org.springframework.security.crypto.password.PasswordEncoder encoder = new BCryptPasswordEncoder();

	@Override
	public String encode(String raw) {

		return encoder.encode(raw);
	}

	@Override
	public boolean matches(String raw, String encoded) {

		return encoder.matches(raw, encoded);
	}
}
