package io.adellafrattina.auth.adapters.out.persistence.entities;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.adellafrattina.auth.domain.entities.User;
import io.adellafrattina.testutils.Tags;

@Tag(Tags.AUTH)
@Tag(Tags.QUICK)
class UserEntityTest {

	@Test
	void defaultConstructor() throws NoSuchMethodException {

		// SETUP
		Constructor<UserMapper> constructor = UserMapper.class.getDeclaredConstructor();
		constructor.setAccessible(true);

		// EXECUTE + VERIFY
		assertThatThrownBy(constructor::newInstance)
			.isInstanceOf(InvocationTargetException.class)
			.hasCauseInstanceOf(UnsupportedOperationException.class);
	}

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
		assertThat(entity.getUsername()).isEqualTo(user.username());
		assertThat(entity.getEmail()).isEqualTo(user.email());
		assertThat(entity.getPassword()).isEqualTo(user.password());
	}

	@Test
	void fromDomainToEntity() {

		// EXECUTE
		final User user = new User("test", "test@test.com", "12345678");

		// EXECUTE
		final UserEntity entity = UserMapper.toEntity(user);

		// VERIFY
		assertThat(user.username()).isEqualTo(entity.getUsername());
		assertThat(user.email()).isEqualTo(entity.getEmail());
		assertThat(user.password()).isEqualTo(entity.getPassword());
	}
}
