package io.adellafrattina.auth.application.services;

import org.jspecify.annotations.NonNull;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.DynamicPropertyRegistry;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;

import static org.assertj.core.api.Assertions.assertThat;

import io.adellafrattina.auth.domain.entities.User;

@SpringBootTest
@Testcontainers
@Tag("slow")
@Tag("service")
class AuthServiceSmokeTest {

	@Container
	static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:16")
			.withDatabaseName("auth_db")
			.withUsername("postgres")
			.withPassword("postgres");

	@DynamicPropertySource
	static void configureProperties(@NonNull DynamicPropertyRegistry registry) {

		registry.add("spring.datasource.url", postgres::getJdbcUrl);
		registry.add("spring.datasource.username", postgres::getUsername);
		registry.add("spring.datasource.password", postgres::getPassword);
	}

	@Autowired
	private AuthService authService;

	@Test
	void userGetsRegisteredSuccessfully() {

		// SETUP
		final String username = "test";
		final String email = "test@test.com";
		final String password = "1234";

		// EXECUTE
		authService.register(username, email, password);
		User user = authService.login(username, email, password);

		// VERIFY
		assertThat(user).isNotNull();
		assertThat(user.getEmail()).isEqualTo(email);
	}
}
