package io.adellafrattina.auth.domain.ports.out;

import java.util.Optional;

import io.adellafrattina.auth.domain.entities.User;

public interface UserRepository {

	User save(User user, String password);
	Optional<User> findByUsername(final String username);
	Optional<User> findByEmail(final String email);
	Optional<String> getPasswordFromUsername(final String username);
}
