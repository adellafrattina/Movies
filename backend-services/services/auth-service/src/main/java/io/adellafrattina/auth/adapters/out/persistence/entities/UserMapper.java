package io.adellafrattina.auth.adapters.out.persistence.entities;

import io.adellafrattina.auth.domain.entities.User;

public class UserMapper {

	private UserMapper() {

		throw new UnsupportedOperationException("Utility class");
	}

	public static UserEntity toEntity(final User user, final String password) {

		return new UserEntity(
				user.username(),
				user.email(),
				password
		);
	}

	public static User toDomain(final UserEntity entity) {

		return new User(
				entity.getUsername(),
				entity.getEmail()
		);
	}
}
