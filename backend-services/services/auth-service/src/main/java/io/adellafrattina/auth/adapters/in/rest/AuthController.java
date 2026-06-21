package io.adellafrattina.auth.adapters.in.rest;

import org.jspecify.annotations.NonNull;

import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import io.adellafrattina.auth.domain.ports.in.LoginUseCase;
import io.adellafrattina.auth.domain.ports.in.RegisterUserUseCase;
import io.adellafrattina.auth.domain.entities.User;
import io.adellafrattina.auth.adapters.in.rest.dto.LoginRequest;
import io.adellafrattina.auth.adapters.in.rest.dto.LoginResponse;
import io.adellafrattina.auth.adapters.in.rest.dto.RegisterRequest;
import io.adellafrattina.auth.domain.exceptions.InvalidCredentianlsException;
import io.adellafrattina.auth.domain.exceptions.InvalidPasswordException;
import io.adellafrattina.auth.domain.exceptions.UsernameAlreadyExistsException;

@RestController
@RequestMapping("/auth")
public class AuthController {

	private final LoginUseCase loginUseCase;
	private final RegisterUserUseCase registerUseCase;

	public AuthController(LoginUseCase loginUseCase, RegisterUserUseCase registerUseCase) {

		this.loginUseCase = loginUseCase;
		this.registerUseCase = registerUseCase;
	}

	@GetMapping("/health")
	public String health() {

		return "{ \"status\": \"ok\" }";
	}

	@PostMapping("/login")
	public LoginResponse login(@RequestBody @NonNull LoginRequest req) {

		try {

			User user = loginUseCase.login(req.username(), req.password());
			return new LoginResponse(
					"ok",
					user.getUsername(),
					user.getEmail(),
					"valid-jwt-token"
			);
		}

		catch (InvalidCredentianlsException e) {

			throw new ResponseStatusException(
					HttpStatus.UNAUTHORIZED,
					e.getMessage()
			);
		}
	}

	@PostMapping("/register")
	public void register(@RequestBody @NonNull RegisterRequest req) {

		try {

			registerUseCase.register(req.username(), req.email(), req.password());
		}

		catch (UsernameAlreadyExistsException e) {

			throw new ResponseStatusException(
					HttpStatus.CONFLICT,
					e.getMessage()
			);
		}

		catch (InvalidPasswordException e) {

			throw new ResponseStatusException(
					HttpStatus.BAD_REQUEST,
					e.getMessage()
			);
		}
	}
}
