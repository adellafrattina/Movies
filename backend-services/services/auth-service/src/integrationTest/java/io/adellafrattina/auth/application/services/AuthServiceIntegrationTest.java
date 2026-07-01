package io.adellafrattina.auth.application.services;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.test.context.jdbc.Sql;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.adellafrattina.auth.domain.entities.User;
import io.adellafrattina.auth.domain.exceptions.UsernameAlreadyExistsException;
import io.adellafrattina.auth.domain.exceptions.InvalidPasswordException;
import io.adellafrattina.testutils.Tags;

@SpringBootTest
@Sql("/drop-users-data.sql")
@Tag(Tags.AUTH)
@Tag("service")
@Tag(Tags.SLOW)
class AuthServiceIntegrationTest {

	@Container
	@ServiceConnection
	static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:16")
			.withDatabaseName("auth_db")
			.withUsername("postgres")
			.withPassword("postgres");

	@Autowired
	private AuthService authService;

	@Test
	void registerSuccessful() {

		// SETUP
		final User userToRegister = new User("test", "test@test.com");
		final String password = "12345678";

		// EXECUTE
		authService.register(userToRegister.username(), userToRegister.email(), password);
		final User loggedUser = authService.login(userToRegister.username(), password);

		// VERIFY
		assertThat(loggedUser.isEqualTo(userToRegister));
	}

	@Test
	void registerFailsForUsernameAlreadyExistsException() {

		// SETUP
		final User user = new User("test", "test@test.com");
		final String password = "12345678";
		authService.register(user.username(), user.email(), password);

		// VERIFY
		assertThatThrownBy(() -> {

			// EXECUTE
			authService.register(user.username(), user.email(), password);

		})
		.isInstanceOf(UsernameAlreadyExistsException.class)
		.hasMessage("User name " + user.username() + " already exists");
	}

	@Test
	void registerFailsForInvalidPasswordException() {

		// SETUP
		final User user = new User("test", "test@test.com");

		// VERIFY
		assertThatThrownBy(() -> {

			// EXECUTE
			authService.register(user.username(), user.email(), "1234567");

		})
		.isInstanceOf(InvalidPasswordException.class)
		.hasMessage("Password must be at least 8 characters");
	}

	@Test
	void loginSuccessful() {

		// SETUP
		final User user = new User("test", "test@test.com");
		final String password = "12345678";
		authService.register(user.username(), user.email(), password);

		// EXECUTE
		final User loggedUser = authService.login(user.username(), password);

		// VERIFY
		assertThat(loggedUser.isEqualTo(user));
	}
}
