package io.adellafrattina.auth.adapters.out.persistence.entities;

import io.adellafrattina.auth.domain.entities.User;

public class UserMapper {

	private UserMapper() {

		throw new UnsupportedOperationException("Utility class");
	}

	public static UserEntity toEntity(User user) {

		return new UserEntity(
				user.username(),
				user.email(),
				user.password()
		);
	}

	public static User toDomain(UserEntity entity) {

		return new User(
				entity.getUsername(),
				entity.getEmail(),
				entity.getPassword()
		);
	}
}
