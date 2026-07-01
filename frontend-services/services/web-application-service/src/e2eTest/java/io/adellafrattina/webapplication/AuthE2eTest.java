package io.adellafrattina.webapplication;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

import org.jspecify.annotations.NonNull;

import org.springframework.boot.test.context.SpringBootTest;

import org.junit.jupiter.api.*;

import static org.assertj.core.api.Assertions.assertThat;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.LoadState;

import org.testcontainers.containers.wait.strategy.Wait;

import io.restassured.http.ContentType;
import static io.restassured.RestAssured.given;

import io.adellafrattina.testutils.Containers;
import io.adellafrattina.testutils.Tags;

@SpringBootTest(
		webEnvironment = SpringBootTest.WebEnvironment.DEFINED_PORT,
		properties = "server.port=8080"
)
@Tag(Tags.WEB)
@Tag(Tags.SLOW)
@Tag("auth")
class AuthE2eTest {

	@BeforeAll
	static void setupApiGateway() {

		Containers.apiGateway
				.dependsOn(Containers.authService)
				.withEnv("AUTH_SERVICE_URL", "http://auth-service:" + Containers.authServicePort)
				.waitingFor(
						Wait.forHttp("/auth/health")
								.forPort(Containers.apiGatewayPort)
								.forStatusCode(200)
								.withStartupTimeout(Duration.ofMinutes(1))
				);
	}

	@BeforeEach
	void startContainers() {

		Containers.authPostgres.start();
		Containers.authService.start();
		Containers.apiGateway.start();
	}

	@AfterEach
	void stopContainers() {

		Containers.authPostgres.stop();
		Containers.authService.stop();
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

	@Test
	void loginSuccessful() {

		// SETUP
		final String host = Containers.apiGateway.getHost();
		final Integer port = Containers.apiGateway.getMappedPort(Containers.apiGatewayPort);
		final String username = "test";
		final String password = "12345678";
		registerUser(username, "test@test.com", password);

		// EXECUTE
		try (Playwright playwright = Playwright.create()) {

			Browser browser = playwright.chromium().launch();
			Page page = browser.newPage();
			setupCORS(page, host, port);

			page.navigate("http://localhost:8080");

			page.getByRole(AriaRole.BUTTON,
					new Page.GetByRoleOptions().setName("Login")
			).click();

			page.waitForLoadState(LoadState.NETWORKIDLE);
			page.locator("#loginUsername").fill(username);
			page.locator("#loginPassword").fill(password);

			page.waitForResponse(
					r -> r.url().contains("/auth/login"),
					() -> {
						page.onceDialog(dialog -> {

							// VERIFY
							assertThat(dialog.message()).isEqualTo("You logged in successfully as " + username);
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

	@Test
	void loginFailsForUserDoesNotExist() {

		// SETUP
		final String host = Containers.apiGateway.getHost();
		final Integer port = Containers.apiGateway.getMappedPort(Containers.apiGatewayPort);

		// EXECUTE
		try (Playwright playwright = Playwright.create()) {

			Browser browser = playwright.chromium().launch();
			Page page = browser.newPage();
			setupCORS(page, host, port);

			page.navigate("http://localhost:8080");

			page.getByRole(AriaRole.BUTTON,
					new Page.GetByRoleOptions().setName("Login")
			).click();

			page.waitForLoadState(LoadState.NETWORKIDLE);
			page.locator("#loginUsername").fill("test");
			page.locator("#loginPassword").fill("12345678");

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

	@Test
	void registerSuccessful() {

		// SETUP
		final String host = Containers.apiGateway.getHost();
		final Integer port = Containers.apiGateway.getMappedPort(Containers.apiGatewayPort);

		// EXECUTE
		try (Playwright playwright = Playwright.create()) {

			Browser browser = playwright.chromium().launch();
			Page page = browser.newPage();
			setupCORS(page, host, port);

			page.navigate("http://localhost:8080");

			page.getByRole(AriaRole.BUTTON,
					new Page.GetByRoleOptions().setName("Login")
			).click();
			page.waitForLoadState(LoadState.NETWORKIDLE);
			page.getByRole(AriaRole.BUTTON,
					new Page.GetByRoleOptions().setName("Register")
			).click();
			page.waitForLoadState(LoadState.NETWORKIDLE);
			page.locator("#regUsername").fill("test");
			page.locator("#regPassword").fill("test@test.com");
			page.locator("#regPassword").fill("12345678");

			page.waitForResponse(
					r -> r.url().contains("/auth/register"),
					() -> {
						page.onceDialog(dialog -> {

							// VERIFY
							assertThat(dialog.message()).isEqualTo("Registration was successful");
							dialog.accept();
						});
						page.getByRole(
								AriaRole.BUTTON,
								new Page.GetByRoleOptions().setName("Register")
						).click();
					}
			);

			// TEARDOWN
			page.close();
			browser.close();
		}
	}

	@Test
	void registerFailsForInvalidPassword() {

		// SETUP
		final String host = Containers.apiGateway.getHost();
		final Integer port = Containers.apiGateway.getMappedPort(Containers.apiGatewayPort);

		// EXECUTE
		try (Playwright playwright = Playwright.create()) {

			Browser browser = playwright.chromium().launch();
			Page page = browser.newPage();
			setupCORS(page, host, port);

			page.navigate("http://localhost:8080");

			page.getByRole(AriaRole.BUTTON,
					new Page.GetByRoleOptions().setName("Login")
			).click();

			page.waitForLoadState(LoadState.NETWORKIDLE);
			page.getByRole(AriaRole.BUTTON,
					new Page.GetByRoleOptions().setName("Register")
			).click();
			page.waitForLoadState(LoadState.NETWORKIDLE);
			page.locator("#regUsername").fill("test");
			page.locator("#regPassword").fill("test@test.com");
			page.locator("#regPassword").fill("1234");

			page.waitForResponse(
					r -> r.url().contains("/auth/register"),
					() -> {
						page.onceDialog(dialog -> {

							// VERIFY
							assertThat(dialog.message()).isEqualTo("Failed to register");
							dialog.accept();
						});
						page.getByRole(
								AriaRole.BUTTON,
								new Page.GetByRoleOptions().setName("Register")
						).click();
					}
			);

			// TEARDOWN
			page.close();
			browser.close();
		}
	}

	@Test
	void registerFailsForUserAlreadyExist() {

		// SETUP
		final String host = Containers.apiGateway.getHost();
		final Integer port = Containers.apiGateway.getMappedPort(Containers.apiGatewayPort);
		final String username = "test";
		final String email = "test@test.com";
		final String password = "12345678";
		registerUser(username, email, password);

		// EXECUTE
		try (Playwright playwright = Playwright.create()) {

			Browser browser = playwright.chromium().launch();
			Page page = browser.newPage();
			setupCORS(page, host, port);

			page.navigate("http://localhost:8080");

			page.getByRole(AriaRole.BUTTON,
					new Page.GetByRoleOptions().setName("Login")
			).click();

			page.waitForLoadState(LoadState.NETWORKIDLE);
			page.getByRole(AriaRole.BUTTON,
					new Page.GetByRoleOptions().setName("Register")
			).click();
			page.waitForLoadState(LoadState.NETWORKIDLE);
			page.locator("#regUsername").fill(username);
			page.locator("#regPassword").fill(email);
			page.locator("#regPassword").fill(password);

			page.waitForResponse(
					r -> r.url().contains("/auth/register"),
					() -> {
						page.onceDialog(dialog -> {

							// VERIFY
							assertThat(dialog.message()).isEqualTo("Failed to register");
							dialog.accept();
						});
						page.getByRole(
								AriaRole.BUTTON,
								new Page.GetByRoleOptions().setName("Register")
						).click();
					}
			);

			// TEARDOWN
			page.close();
			browser.close();
		}
	}
}
