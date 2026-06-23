package io.adellafrattina.auth.adapters.out.persistence.entities;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

import io.adellafrattina.auth.domain.entities.User;
import io.adellafrattina.testutils.Tags;

@Tag(Tags.AUTH)
@Tag(Tags.QUICK)
class UserEntityTest {

	@Test
	void settersInstantiateUserEntityClassCorrectly() {

		// SETUP
		final String username = "test";
		final String email = "test@test.com";
		final String password = "12345678";

		// EXECUTE
		UserEntity entity = new UserEntity();
		entity.setUsername(username);
		entity.setEmail(email);
		entity.setPassword(password);

		// VERIFY
		assertThat(entity.getUsername()).isEqualTo(username);
		assertThat(entity.getEmail()).isEqualTo(email);
		assertThat(entity.getPassword()).isEqualTo(password);
	}

	@Test
	void fromEntityToDomain() {

		// EXECUTE
		final UserEntity entity = new UserEntity("test", "test@test.com", "12345678");

		// EXECUTE
		final User user = UserMapper.toDomain(entity);

		// VERIFY
		assertThat(entity.getUsername()).isEqualTo(user.getUsername());
		assertThat(entity.getEmail()).isEqualTo(user.getEmail());
		assertThat(entity.getPassword()).isEqualTo(user.getPassword());
	}

	@Test
	void fromDomainToEntity() {

		// EXECUTE
		final User user = new User("test", "test@test.com", "12345678");

		// EXECUTE
		final UserEntity entity = UserMapper.toEntity(user);

		// VERIFY
		assertThat(user.getUsername()).isEqualTo(entity.getUsername());
		assertThat(user.getEmail()).isEqualTo(entity.getEmail());
		assertThat(user.getPassword()).isEqualTo(entity.getPassword());
	}
}
