package io.adellafrattina.catalog.adapters.in.rest;

import io.adellafrattina.catalog.adapters.in.rest.dto.AddMovieRequest;
import io.adellafrattina.catalog.adapters.in.rest.dto.AddMovieResponse;
import io.adellafrattina.catalog.adapters.in.rest.dto.RemoveMovieResponse;
import io.adellafrattina.catalog.adapters.in.rest.dto.SearchMovieResponse;
import io.adellafrattina.catalog.domain.entities.Genre;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.test.context.jdbc.Sql;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.postgresql.PostgreSQLContainer;

import io.restassured.RestAssured;
import static io.restassured.RestAssured.given;

import io.adellafrattina.testutils.Tags;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Sql("/drop-movies-data.sql")
@Tag(Tags.CATALOG)
@Tag(Tags.SLOW)
@Tag("rest")
@Tag("controller")
class CatalogControllerIntegrationTest {

	@LocalServerPort
	private int port;

	@Container
	@ServiceConnection
	private final static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:16")
			.withDatabaseName("catalog_db")
			.withUsername("postgres")
			.withPassword("postgres");

	@Autowired
	private CatalogController catalogController;

	@BeforeEach
	void setup() {

		RestAssured.port = port;
	}

	@Test
	void healthReturns200() {

		// EXECUTE
		final String response =
		given()
				.contentType("application/json")
		.when()
				.get("/catalog/health")
		.then()
				.statusCode(200)
				.extract()
				.asString();

		// VERIFY
		assertThat(response).isEqualTo("{ \"status\": \"ok\" }");
	}

	@Test
	void addSuccessful() {

		// SETUP
		final String body = """
		{
		  "id": "1",
		  "name": "name",
		  "year": "2000",
		  "director": "director",
		  "genre": "ACTION"
		}
		""";

		// EXECUTE + VERIFY
		given()
				.contentType("application/json")
				.body(body)
		.when()
				.post("/catalog/add")
		.then()
				.statusCode(200);
	}

	@Test
	void addFailsForGenre() {

		// SETUP
		final String body = """
		{
		  "name": "name",
		  "year": "2000",
		  "director": "director",
		  "genre": "ROMANCE"
		}
		""";

		// EXECUTE + VERIFY
		given()
				.contentType("application/json")
				.body(body)
		.when()
				.post("/catalog/add")
		.then()
				.statusCode(400);
	}

	@Test
	void addFailsForYear() {

		// SETUP
		final String body = """
		{
		  "name": "name",
		  "year": "2000A",
		  "director": "director",
		  "genre": "ROMANCE"
		}
		""";

		// EXECUTE + VERIFY
		given()
				.contentType("application/json")
				.body(body)
		.when()
				.post("/catalog/add")
		.then()
				.statusCode(400);
	}

	@Test
	void removeSuccessful() {

		// SETUP
		final AddMovieRequest request = new AddMovieRequest(1, "name", 2000, "director", Genre.ACTION);
		final Integer id = catalogController.add(request).id();
		final String body = """
		{
		  "id": "%s"
		}
		""".formatted(id);

		// EXECUTE
		final RemoveMovieResponse response =
		given()
				.contentType("application/json")
				.body(body)
		.when()
				.delete("/catalog/remove")
		.then()
				.statusCode(200)
				.extract()
				.as(RemoveMovieResponse.class);

		// VERIFY
		assertThat(response.name()).isEqualTo(request.name());
		assertThat(response.year()).isEqualTo(request.year());
		assertThat(response.director()).isEqualTo(request.director());
		assertThat(response.genre()).isEqualTo(request.genre());
	}

	@Test
	void removeFails() {

		// EXECUTE + VERIFY
		given()
				.contentType("application/json")
		.when()
				.delete("/catalog/remove")
		.then()
				.statusCode(400);
	}

	@Test
	void searchByIdSuccessful() {

		// SETUP
		final AddMovieRequest request = new AddMovieRequest(1, "name", 2000, "director", Genre.ACTION);
		final Integer id = catalogController.add(request).id();

		// EXECUTE
		final SearchMovieResponse response =
		given()
				.contentType("application/json")
				.queryParam("by", "id")
				.queryParam("data", "" + id)
		.when()
				.get("/catalog/search")
		.then()
				.statusCode(200)
				.extract()
				.as(SearchMovieResponse.class);

		// VERIFY
		assertThat(response.movies().get(0).name()).isEqualTo(request.name());
		assertThat(response.movies().get(0).year()).isEqualTo(request.year());
		assertThat(response.movies().get(0).director()).isEqualTo(request.director());
		assertThat(response.movies().get(0).genre()).isEqualTo(request.genre());
	}

	@Test
	void searchByIdFailsForWrongId() {

		// SETUP
		final AddMovieRequest request = new AddMovieRequest(1, "name", 2000, "director", Genre.ACTION);
		final Integer id = catalogController.add(request).id();

		// EXECUTE + VERIFY
		given()
				.contentType("application/json")
				.queryParam("by", "id")
				.queryParam("data", id + 1)
		.when()
				.get("/catalog/search")
		.then()
				.statusCode(500);
	}

	@Test
	void searchByNameSuccessful() {

		// SETUP
		final String name = "name";
		final AddMovieRequest request = new AddMovieRequest(1, name, 2000, "director", Genre.ACTION);
		catalogController.add(request);

		// EXECUTE
		final SearchMovieResponse response =
			given()
					.contentType("application/json")
					.queryParam("by", "name")
					.queryParam("data", name)
			.when()
					.get("/catalog/search")
			.then()
					.statusCode(200)
					.extract()
					.as(SearchMovieResponse.class);

		// VERIFY
		assertThat(response.movies().get(0).name()).isEqualTo(request.name());
		assertThat(response.movies().get(0).year()).isEqualTo(request.year());
		assertThat(response.movies().get(0).director()).isEqualTo(request.director());
		assertThat(response.movies().get(0).genre()).isEqualTo(request.genre());
	}
}
