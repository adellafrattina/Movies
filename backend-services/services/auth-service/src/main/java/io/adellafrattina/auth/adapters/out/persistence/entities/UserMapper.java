package io.adellafrattina.auth.adapters.out.persistence.entities;

import io.adellafrattina.auth.domain.entities.User;

public class UserMapper {

	private UserMapper() {}

	public static UserEntity toEntity(User user) {

		return new UserEntity(
				user.getUsername(),
				user.getEmail(),
				user.getPassword()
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
