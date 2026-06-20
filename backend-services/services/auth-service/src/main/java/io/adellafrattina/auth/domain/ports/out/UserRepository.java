package io.adellafrattina.auth.domain.ports.out;

import java.util.Optional;

import io.adellafrattina.auth.domain.entities.User;

public interface UserRepository {

	User save(User user);
	Optional<User> findByUsername(String id);
	Optional<User> findByEmail(String email);
}
