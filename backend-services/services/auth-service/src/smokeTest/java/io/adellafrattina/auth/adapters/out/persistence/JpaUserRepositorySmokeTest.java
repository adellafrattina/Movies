package io.adellafrattina.auth.adapters.out.persistence;

import io.adellafrattina.auth.domain.exceptions.RepositoryConnectionException;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.beans.factory.annotation.Autowired;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.postgresql.PostgreSQLContainer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.adellafrattina.auth.domain.entities.User;

@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
@Tag("slow")
@Tag("repository")
class JpaUserRepositorySmokeTest {

	@Container
	@ServiceConnection
	static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:16")
			.withDatabaseName("auth_db")
			.withUsername("postgres")
			.withPassword("postgres")
			.withInitScript("test-users-data.sql");

	@Autowired
	private JpaUserRepository userRepository;

	@Test
	void saveSucceeds() {

		// SETUP
		User user = new User("test2", "test2@test.com", "1234");

		// EXECUTE
		User savedUser = userRepository.save(user);

		// VERIFY
		assertThat(savedUser.isEqualTo(user)).isTrue();
	}

	@Test
	void saveFails() {

		// SETUP
		User user = new User("test2", "test2@test.com", "1234");
		postgres.stop();

		// EXECUTE + VERIFY
		assertThatThrownBy(() -> {

			userRepository.save(user);

		}).isInstanceOf(RepositoryConnectionException.class);
	}

	@Test
	void findByEmailReturnsCorrectUser() {

		// EXECUTE
		var user = userRepository.findByEmail("test@test.com");

		// VERIFY
		assertThat(user).isPresent();
	}

	@Test
	void findByIdReturnsCorrectUser() {

		// EXECUTE
		var user = userRepository.findByUsername("test");

		// VERIFY
		assertThat(user).isPresent();
	}
}
