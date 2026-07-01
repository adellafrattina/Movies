package io.adellafrattina.webapplication;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

import org.jspecify.annotations.NonNull;

import org.springframework.boot.test.context.SpringBootTest;

import org.junit.jupiter.api.*;

import static org.assertj.core.api.Assertions.assertThat;

import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.Browser;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.options.AriaRole;

import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.containers.wait.strategy.WaitAllStrategy;

import io.restassured.http.ContentType;
import static io.restassured.RestAssured.given;

import io.adellafrattina.testutils.Tags;
import io.adellafrattina.testutils.Containers;

@SpringBootTest(
		webEnvironment = SpringBootTest.WebEnvironment.DEFINED_PORT,
		properties = "server.port=8080"
)
@Tag(Tags.WEB)
@Tag(Tags.SLOW)
@Tag("catalog")
class CatalogE2eTest {

	@BeforeAll
	static void setupApiGateway() {

		Containers.apiGateway
				.dependsOn(Containers.authService, Containers.catalogService)
				.withEnv("AUTH_SERVICE_URL", "http://auth-service:" + Containers.authServicePort)
				.withEnv("CATALOG_SERVICE_URL", "http://catalog-service:" + Containers.catalogServicePort)
				.setWaitStrategy(
						new WaitAllStrategy()
								.withStrategy(
										Wait.forHttp("/auth/health")
												.forPort(Containers.apiGatewayPort)
												.forStatusCode(200)
								)
								.withStrategy(
										Wait.forHttp("/catalog/health")
												.forPort(Containers.apiGatewayPort)
												.forStatusCode(200)
								)
								.withStartupTimeout(Duration.ofMinutes(1))
				);
	}

	@BeforeEach
	void startContainers() {

		Containers.authPostgres.start();
		Containers.catalogPostgres.start();
		Containers.authService.start();
		Containers.catalogService.start();
		Containers.apiGateway.start();
	}

	@AfterEach
	void stopContainers() {

		Containers.authPostgres.stop();
		Containers.catalogPostgres.stop();
		Containers.authService.stop();
		Containers.catalogService.stop();
		Containers.apiGateway.stop();
	}

	private void setupCORS(final @NonNull Page page, final String host, final Integer port) {

		page.addInitScript("""
					window.TEST_BASE_URL = 'http://%s:%s';
					""".formatted(host, port)
		);
	}

	private void registerUser(final String username, final String email, final String password) {

		final String host = Containers.apiGateway.getHost();
		final Integer port = Containers.apiGateway.getMappedPort(Containers.apiGatewayPort);
		final String baseUrl = "http://" + host + ":" + port;
		final Map<String, String> registerRequest = new HashMap<>();
		registerRequest.put("username", username);
		registerRequest.put("email", email);
		registerRequest.put("password", password);
		given()
				.baseUri(baseUrl)
				.contentType(ContentType.JSON)
				.body(registerRequest)
		.when()
				.post("/auth/register")
		.then()
				.statusCode(200);
	}

	private void login(final String username, final String password) {

		final String host = Containers.apiGateway.getHost();
		final Integer port = Containers.apiGateway.getMappedPort(Containers.apiGatewayPort);
		final String baseUrl = "http://" + host + ":" + port;
		final Map<String, String> loginRequest = new HashMap<>();
		loginRequest.put("username", username);
		loginRequest.put("password", password);
		given()
				.baseUri(baseUrl)
				.contentType(ContentType.JSON)
				.body(loginRequest)
		.when()
				.post("/auth/login")
		.then()
				.statusCode(200);
	}

	private void addMovie(final Integer id, final String name, final int year, final String director, final String genre) {

		final String host = Containers.apiGateway.getHost();
		final Integer port = Containers.apiGateway.getMappedPort(Containers.apiGatewayPort);
		final String baseUrl = "http://" + host + ":" + port;
		final String body = """
		{
		  "id": "%d",
		  "name": "%s",
		  "year": "%d",
		  "director": "%s",
		  "genre": "%s"
		}
		""".formatted(id, name, year, director, genre);
		given()
				.baseUri(baseUrl)
				.contentType(ContentType.JSON)
				.body(body)
		.when()
				.post("/catalog/add")
		.then()
				.statusCode(200);
	}

	@Test
	void searchByNameSuccessful() {

		// SETUP
		final String host = Containers.apiGateway.getHost();
		final Integer port = Containers.apiGateway.getMappedPort(Containers.apiGatewayPort);
		final Integer expectedId = 1;
		final String expectedName = "name";
		final int expectedYear = 2000;
		final String expectedDirector = "director";
		final String expectedGenre = "ACTION";
		addMovie(expectedId, expectedName, expectedYear, expectedDirector, expectedGenre);

		// EXECUTE
		try (Playwright playwright = Playwright.create()) {

			Browser browser = playwright.chromium().launch();
			Page page = browser.newPage();
			setupCORS(page, host, port);

			page.navigate("http://localhost:8080");

			page.locator("#searchInput").fill("nam");
			page.getByRole(AriaRole.BUTTON,
					new Page.GetByRoleOptions().setName("Search")
			).click();

			page.locator("#results .movie-item").first().waitFor();
			page.locator("#results .movie-item").first().click();

			page.waitForURL("**/movie-details.html**");

			Locator details = page.locator("#movieDetails");

			final String name = details.locator("h2").textContent();
			final String id = details.locator("p").nth(0).textContent();
			final String year = details.locator("p").nth(1).textContent();
			final String director = details.locator("p").nth(2).textContent();
			final String genre = details.locator("p").nth(3).textContent();

			// VERIFY
			assertThat(name).contains(expectedName);
			assertThat(id).contains("" + expectedId);
			assertThat(year).contains("" + expectedYear);
			assertThat(director).contains(expectedDirector);
			assertThat(genre).contains(expectedGenre);

			// TEARDOWN
			page.close();
			browser.close();
		}
	}
}
