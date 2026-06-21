package io.adellafrattina.webapplication;

import java.util.Map;
import java.util.HashMap;
import java.time.Duration;

import org.springframework.boot.test.context.SpringBootTest;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

import com.microsoft.playwright.*;
import com.microsoft.playwright.options.LoadState;
import com.microsoft.playwright.options.AriaRole;

import org.testcontainers.containers.Network;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.wait.strategy.Wait;

import io.restassured.http.ContentType;
import static io.restassured.RestAssured.given;

import io.adellafrattina.testutils.Tags;

@SpringBootTest(
		webEnvironment = SpringBootTest.WebEnvironment.DEFINED_PORT,
		properties = "server.port=8080"
)
@Testcontainers
@Tag(Tags.SLOW)
class WebApplicationSmokeTest {

	static final Network network = Network.newNetwork();
	static final int apiGatewayPort = 8081;
	static final int authServicePort = 8082;

	@Container
	final PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:16")
			.withNetwork(network)
			.withDatabaseName("auth_db")
			.withUsername("postgres")
			.withPassword("postgres")
			.withNetworkAliases("postgres");

	@Container
	final GenericContainer<?> authService = new GenericContainer<>("movies-backend-auth-service:latest")
			.dependsOn(postgres)
			.withNetwork(network)
			.withExposedPorts(authServicePort)
			.withEnv("SERVER_PORT", "" + authServicePort)
			.withEnv("SPRING_DATASOURCE_URL", "jdbc:postgresql://postgres:5432/auth_db")
			.withEnv("SPRING_DATASOURCE_USERNAME", "postgres")
			.withEnv("SPRING_DATASOURCE_PASSWORD", "postgres")
			.withNetworkAliases("auth-service")
			.waitingFor(
					Wait.forHttp("/auth/health")
							.forPort(authServicePort)
							.forStatusCode(200)
							.withStartupTimeout(Duration.ofSeconds(10))
			);

	@Container
	final GenericContainer<?> apiGateway = new GenericContainer<>("movies-backend-api-gateway:latest")
			.dependsOn(authService)
			.withNetwork(network)
			.withExposedPorts(apiGatewayPort)
			.withEnv("FRONTEND_URL", "http://localhost:8080")
			.withEnv("SERVER_PORT", "" + apiGatewayPort)
			.withEnv("AUTH_SERVICE_URL", "http://auth-service:" + authServicePort)
			.waitingFor(
					Wait.forHttp("/auth/health")
							.forPort(apiGatewayPort)
							.forStatusCode(200)
							.withStartupTimeout(Duration.ofSeconds(20))
			);

	@Test
	void healthReturns200() {

		// SETUP
		final String host = authService.getHost();
		final Integer port = authService.getMappedPort(authServicePort);
		final String baseUrl = "http://" + host + ":" + port;

		// EXECUTE + VERIFY
		given()
				.baseUri(baseUrl)
				.contentType(ContentType.JSON)
		.when()
				.get("/auth/health")
		.then()
				.statusCode(200);
	}

	@Test
	void healthFromGatewayReturns200() {

		// SETUP
		final String host = apiGateway.getHost();
		final Integer port = apiGateway.getMappedPort(apiGatewayPort);
		final String baseUrl = "http://" + host + ":" + port;

		// EXECUTE + VERIFY
		given()
				.baseUri(baseUrl)
				.contentType(ContentType.JSON)
		.when()
				.get("/auth/health")
		.then()
				.statusCode(200);
	}

	@Test
	@Tag(Tags.EXCEPTION)
	void loginFromGatewayWithInvalidCredentialsReturns401() {

		// SETUP
		final String host = apiGateway.getHost();
		final Integer port = apiGateway.getMappedPort(apiGatewayPort);
		final String baseUrl = "http://" + host + ":" + port;
		final Map<String, String> loginRequest = new HashMap<>();
		loginRequest.put("username", "test");
		loginRequest.put("password", "1234");

		// EXECUTE + VERIFY
		given()
				.baseUri(baseUrl)
				.contentType(ContentType.JSON)
				.body(loginRequest)
		.when()
				.post("/auth/login")
		.then()
				.statusCode(401);
	}

	@Test
	void testHtmlSite() {

		// SETUP
		final String host = apiGateway.getHost();
		final Integer port = apiGateway.getMappedPort(apiGatewayPort);

		// EXECUTE
		try (Playwright playwright = Playwright.create()) {

			Browser browser = playwright.chromium().launch();
			Page page = browser.newPage();

			page.addInitScript("""
				window.TEST_BASE_URL = 'http://%s:%s';
				""".formatted(host, port)
			);

			page.navigate("http://localhost:8080");

			page.getByRole(AriaRole.BUTTON,
					new Page.GetByRoleOptions().setName("Login")
			).click();

			page.waitForLoadState(LoadState.NETWORKIDLE);
			page.locator("#loginUsername").fill("test");
			page.locator("#loginPassword").fill("1234");

			page.waitForResponse(
					r -> r.url().contains("/auth/login"),
					() -> {
						page.onceDialog(dialog -> {
							// VERIFY
							assertThat(dialog.message()).isEqualTo("Failed to login");
							dialog.accept();
						});
						page.getByRole(
								AriaRole.BUTTON,
								new Page.GetByRoleOptions().setName("Login")
						).click();
					}
			);

			// TEARDOWN
			page.close();
			browser.close();
		}
	}
}
