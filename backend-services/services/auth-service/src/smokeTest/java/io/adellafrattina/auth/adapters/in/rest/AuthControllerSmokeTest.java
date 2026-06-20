package io.adellafrattina.auth.adapters.in.rest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.test.annotation.DirtiesContext;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.postgresql.PostgreSQLContainer;

import io.restassured.RestAssured;
import static io.restassured.RestAssured.given;

import io.adellafrattina.auth.application.services.AuthService;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
@Tag("slow")
@Tag("rest")
@Tag("controller")
class AuthControllerSmokeTest {

	@LocalServerPort
	int port;

	@Container
	@ServiceConnection
	static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:16")
			.withDatabaseName("auth_db")
			.withUsername("postgres")
			.withPassword("postgres");

	@Autowired
	private AuthService authService;

	@BeforeEach
	void setup() {

		RestAssured.port = port;
	}

	@Test
	void registerReturns200() {

		String body = """
		{
		  "username": "test",
		  "email": "test@test.com",
		  "password": "1234"
		}
		""";

		given()
				.contentType("application/json")
				.body(body)
		.when()
				.post("/auth/register")
		.then()
				.statusCode(200);
	}

	@Test
	void loginReturns200() {

		authService.register("test", "test@test.com", "1234");

		String body = """
		{
		  "username": "test",
		  "email": "test@test.com",
		  "password": "1234"
		}
		""";

		given()
				.contentType("application/json")
				.body(body)
		.when()
				.post("/auth/login")
		.then()
				.statusCode(200);
	}
}
