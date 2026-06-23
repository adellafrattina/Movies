package io.adellafrattina.auth.adapters.in.rest;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

import io.adellafrattina.auth.domain.ports.in.LoginUseCase;
import io.adellafrattina.auth.domain.ports.in.RegisterUserUseCase;
import io.adellafrattina.auth.adapters.in.rest.dto.LoginRequest;
import io.adellafrattina.auth.adapters.in.rest.dto.LoginResponse;
import io.adellafrattina.auth.adapters.in.rest.dto.RegisterRequest;
import io.adellafrattina.auth.domain.entities.User;
import io.adellafrattina.auth.domain.exceptions.InvalidCredentialsException;
import io.adellafrattina.auth.domain.exceptions.InvalidPasswordException;
import io.adellafrattina.auth.domain.exceptions.UsernameAlreadyExistsException;
import io.adellafrattina.testutils.Tags;

@ExtendWith(MockitoExtension.class)
@Tag(Tags.AUTH)
@Tag(Tags.QUICK)
class AuthControllerTest {

	@Mock
	private LoginUseCase loginUseCase;

	@Mock
	private RegisterUserUseCase registerUseCase;

	@InjectMocks
	private AuthController authController;

	@Test
	void healthReturnsStatusOk() {

		// EXECUTE
		String response = authController.health();

		// VERIFY
		assertThat(response).isEqualTo("{ \"status\": \"ok\" }");
	}

	@Test
	void loginSucceeds() {

		// SETUP
		final LoginRequest request = new LoginRequest("test", "1234");
		Mockito.when(loginUseCase.login(request.username(), request.password())).thenReturn(
				new User(
						request.username(),
						"test@test.com",
						request.password()
				)
		);

		// EXECUTE
		final LoginResponse response = authController.login(request);

		// VERIFY
		Mockito.verify(loginUseCase).login(request.username(), request.password());
		assertThat(response.status()).isEqualTo("ok");
		assertThat(response.username()).isEqualTo(request.username());
		assertThat(response.email()).isEqualTo("test@test.com");
	}

	@Test
	@Tag(Tags.EXCEPTION)
	void loginFails() {

		// SETUP
		final LoginRequest request = new LoginRequest("test", "1234");
		Mockito.when(loginUseCase.login(request.username(), request.password())).thenThrow(
			new InvalidCredentialsException("InvalidCredentialsException")
		);

		// EXECUTE + VERIFY
		assertThatThrownBy(() -> {

			authController.login(request);
			Mockito.verify(loginUseCase).login(request.username(), request.password());

		})
		.isInstanceOfSatisfying(ResponseStatusException.class, (exception) -> {
			assertThat(exception.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
		})
		.hasMessage("401 UNAUTHORIZED \"InvalidCredentialsException\"");
	}

	@Test
	void registerSucceeds() {

		// SETUP
		final RegisterRequest request = new RegisterRequest("test", "test@test.com", "1234");

		// EXECUTE
		authController.register(request);

		// VERIFY
		Mockito.verify(registerUseCase).register(request.username(), request.email(), request.password());
	}

	@Test
	@Tag(Tags.EXCEPTION)
	void registerFailsForUsernameAlreadyExists() {

		// SETUP
		final RegisterRequest request = new RegisterRequest("test", "test@test.com", "1234");
		Mockito.doThrow(new UsernameAlreadyExistsException("UsernameAlreadyExistsException"))
				.when(registerUseCase)
				.register(request.username(), request.email(), request.password());

		// EXECUTE + VERIFY
		assertThatThrownBy(() -> {
			authController.register(request);
		})
		.isInstanceOfSatisfying(ResponseStatusException.class, (exception) -> {
			assertThat(exception.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
		})
		.hasMessage("409 CONFLICT \"UsernameAlreadyExistsException\"");
	}

	@Test
	@Tag(Tags.EXCEPTION)
	void registerFailsForInvalidPassword() {

		// SETUP
		final RegisterRequest request = new RegisterRequest("test", "test@test.com", "1234");
		Mockito.doThrow(new InvalidPasswordException("InvalidPasswordException"))
				.when(registerUseCase)
				.register(request.username(), request.email(), request.password());

		// EXECUTE + VERIFY
		assertThatThrownBy(() -> {
			authController.register(request);
		})
		.isInstanceOfSatisfying(ResponseStatusException.class, (exception) -> {
			assertThat(exception.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
		})
		.hasMessage("400 BAD_REQUEST \"InvalidPasswordException\"");
	}
}
