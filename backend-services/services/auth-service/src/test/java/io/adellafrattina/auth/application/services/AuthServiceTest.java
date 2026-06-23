package io.adellafrattina.auth.application.services;

import java.util.Optional;

import io.adellafrattina.auth.domain.exceptions.InvalidCredentialsException;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

import io.adellafrattina.auth.domain.ports.out.UserRepository;
import io.adellafrattina.auth.domain.ports.out.PasswordEncoder;
import io.adellafrattina.auth.domain.entities.User;
import io.adellafrattina.auth.domain.exceptions.InvalidPasswordException;
import io.adellafrattina.auth.domain.exceptions.UsernameAlreadyExistsException;
import io.adellafrattina.testutils.Tags;

@ExtendWith(MockitoExtension.class)
@Tag(Tags.AUTH)
@Tag(Tags.QUICK)
class AuthServiceTest {

	@Mock
	private UserRepository userRepository;

	@Mock
	private PasswordEncoder passwordEncoder;

	@InjectMocks
	private AuthService authService;

	@Test
	void registerSucceeds() {

		// SETUP
		final String username = "test";
		final String email = "test@test.com";
		final String password = "12345678";
		Mockito.when(userRepository.findByUsername(username)).thenReturn(Optional.empty());
		Mockito.when(passwordEncoder.encode(password)).thenReturn("encodedPassword");
		final User user = new User(username, email, "encodedPassword");
		Mockito.when(userRepository.save(user)).thenReturn(user);

		// EXECUTE
		authService.register(username, email, password);

		// VERIFY
		Mockito.verify(userRepository).findByUsername(username);
		Mockito.verify(passwordEncoder).encode(password);
		Mockito.verify(userRepository).save(user);
	}

	@Test
	@Tag(Tags.EXCEPTION)
	void registerFailsForUsernameAlreadyExistsException() {

		// SETUP
		final String username = "test";
		final String email = "test@test.com";
		final String password = "12345678";
		Mockito.when(userRepository.findByUsername(username)).thenReturn(Optional.of(new User(username, email, password)));

		// VERIFY
		assertThatThrownBy(() -> {

			// EXECUTE
			authService.register(username, email, password);
			Mockito.verify(userRepository).findByUsername(username);

		})
		.isInstanceOf(UsernameAlreadyExistsException.class)
		.hasMessage("User name " + username + " already exists");
	}

	@Test
	@Tag(Tags.EXCEPTION)
	void registerFailsForInvalidPasswordException() {

		// SETUP
		final String username = "test";
		final String email = "test@test.com";
		final String password = "1234567";
		Mockito.when(userRepository.findByUsername(username)).thenReturn(Optional.empty());

		// VERIFY
		assertThatThrownBy(() -> {

			// EXECUTE
			authService.register(username, email, password);
			Mockito.verify(userRepository).findByUsername(username);

		})
		.isInstanceOf(InvalidPasswordException.class)
		.hasMessage("Password must be at least 8 characters");
	}

	@Test
	void loginSucceeds() {

		// SETUP
		final String username = "test";
		final String password = "12345678";
		final User loggingUser = new User(username, "test@test.com", password);
		Mockito.when(userRepository.findByUsername(username)).thenReturn(Optional.of(loggingUser));
		Mockito.when(passwordEncoder.matches(password, loggingUser.password())).thenReturn(true);

		// EXECUTE
		final User loggedUser = authService.login(username, password);
		Mockito.verify(userRepository).findByUsername(username);
		Mockito.verify(passwordEncoder).matches(password, loggingUser.password());

		// VERIFY
		assertThat(loggingUser.isEqualTo(loggedUser)).isTrue();
	}

	@Test
	@Tag(Tags.EXCEPTION)
	void loginFailsForUserNotFoundException() {

		// SETUP
		final String username = "test";
		final String password = "12345678";
		Mockito.when(userRepository.findByUsername(username)).thenReturn(Optional.empty());

		// VERIFY
		assertThatThrownBy(() -> {

			// EXECUTE
			authService.login(username, password);
			Mockito.verify(userRepository).findByUsername(username);

		})
		.isInstanceOf(InvalidCredentialsException.class)
		.hasMessage("User not found");
	}

	@Test
	@Tag(Tags.EXCEPTION)
	void loginFailsForInvalidCredentialsException() {

		// SETUP
		final String username = "test";
		final String password = "12345678";
		final User loggingUser = new User(username, "test@test.com", "87654321");
		Mockito.when(userRepository.findByUsername(username)).thenReturn(Optional.of(loggingUser));
		Mockito.when(passwordEncoder.matches(password, loggingUser.password())).thenReturn(false);

		// VERIFY
		assertThatThrownBy(() -> {

			// EXECUTE
			authService.login(username, password);
			Mockito.verify(userRepository).findByUsername(username);

		})
		.isInstanceOf(InvalidCredentialsException.class)
		.hasMessage("Invalid credentials");
	}
}
