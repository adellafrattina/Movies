package io.adellafrattina.auth.adapters.out.persistence;

import java.util.Optional;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.jdbc.Sql;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.postgresql.PostgreSQLContainer;

import static org.assertj.core.api.Assertions.assertThat;

import io.adellafrattina.auth.domain.entities.User;
import io.adellafrattina.testutils.Tags;

@SpringBootTest
@Sql("/drop-users-data.sql")
@Tag(Tags.AUTH)
@Tag("jpa")
@Tag("repository")
@Tag(Tags.SLOW)
class JpaURIntegrationTest {

	@Container
	@ServiceConnection
	static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:16")
			.withDatabaseName("auth_db")
			.withUsername("postgres")
			.withPassword("postgres");

	@Autowired
	private JpaUserRepository userRepository;

	@Test
	void saveSucceeds() {

		// SETUP
		User user = new User("test2", "test2@test.com");

		// EXECUTE
		User savedUser = userRepository.save(user, "12345678");

		// VERIFY
		assertThat(savedUser.isEqualTo(user)).isTrue();
	}

	@Test
	void findByEmailReturnsCorrectUser() {

		// SETUP
		userRepository.save(new User("test", "test@test.com"), "12345678");

		// EXECUTE
		Optional<User> user = userRepository.findByEmail("test@test.com");

		// VERIFY
		assertThat(user).isPresent();
	}

	@Test
	void findByUsernameReturnsCorrectUser() {

		// SETUP
		userRepository.save(new User("test", "test@test.com"), "12345678");

		// EXECUTE
		Optional<User> user = userRepository.findByUsername("test");

		// VERIFY
		assertThat(user).isPresent();
	}
}
