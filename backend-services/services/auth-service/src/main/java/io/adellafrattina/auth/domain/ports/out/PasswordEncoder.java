package io.adellafrattina.auth.domain.ports.out;

public interface PasswordEncoder {

	String encode(String raw);
	boolean matches(String raw, String encoded);
}
