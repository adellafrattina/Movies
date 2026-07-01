package io.adellafrattina.auth.application.services;

import java.util.NoSuchElementException;
import java.util.Optional;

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
import io.adellafrattina.auth.domain.exceptions.InvalidCredentialsException;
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
		final String encodedPassword = "encodedPassword";
		Mockito.when(userRepository.findByUsername(username)).thenReturn(Optional.empty());
		Mockito.when(passwordEncoder.encode(password)).thenReturn(encodedPassword);
		final User user = new User(username, email);
		Mockito.when(userRepository.save(user, encodedPassword)).thenReturn(user);

		// EXECUTE
		authService.register(username, email, password);

		// VERIFY
		Mockito.verify(userRepository).findByUsername(username);
		Mockito.verify(passwordEncoder).encode(password);
		Mockito.verify(userRepository).save(user, encodedPassword);
	}

	@Test
	@Tag(Tags.EXCEPTION)
	void registerFailsForUsernameAlreadyExistsException() {

		// SETUP
		final String username = "test";
		final String email = "test@test.com";
		final String password = "12345678";
		Mockito.when(userRepository.findByUsername(username)).thenReturn(Optional.of(new User(username, email)));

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
		final String encodedPassword = "encodedPassword";
		final User loggingUser = new User(username, "test@test.com");
		Mockito.when(userRepository.findByUsername(username)).thenReturn(Optional.of(loggingUser));
		Mockito.when(userRepository.getPasswordFromUsername(username)).thenReturn(Optional.of(encodedPassword));
		Mockito.when(passwordEncoder.matches(password, encodedPassword)).thenReturn(true);

		// EXECUTE
		final User loggedUser = authService.login(username, password);

		// VERIFY
		Mockito.verify(userRepository).findByUsername(username);
		Mockito.verify(userRepository).getPasswordFromUsername(username);
		Mockito.verify(passwordEncoder).matches(password, encodedPassword);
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
		final String encodedPassword = "encodedPassword";
		final User loggingUser = new User(username, "test@test.com");
		Mockito.when(userRepository.findByUsername(username)).thenReturn(Optional.of(loggingUser));
		Mockito.when(userRepository.getPasswordFromUsername(username)).thenReturn(Optional.of(encodedPassword));
		Mockito.when(passwordEncoder.matches(password, encodedPassword)).thenReturn(false);

		// VERIFY
		assertThatThrownBy(() -> {

			// EXECUTE
			authService.login(username, "12345678");
			Mockito.verify(userRepository).findByUsername(username);
			Mockito.verify(userRepository).getPasswordFromUsername(username);

		})
		.isInstanceOf(InvalidCredentialsException.class)
		.hasMessage("Invalid credentials");
	}

	@Test
	@Tag(Tags.EXCEPTION)
	void loginFailsForNoSuchElementException() {

		// SETUP
		final String username = "test";
		final String password = "12345678";
		final String encodedPassword = "encodedPassword";
		final User loggingUser = new User(username, "test@test.com");
		Mockito.when(userRepository.findByUsername(username)).thenReturn(Optional.of(loggingUser));
		Mockito.when(userRepository.getPasswordFromUsername(username)).thenReturn(Optional.empty());

		// VERIFY
		assertThatThrownBy(() -> {

			// EXECUTE
			authService.login(username, "12345678");
			Mockito.verify(userRepository).findByUsername(username);
			Mockito.verify(userRepository).getPasswordFromUsername(username);

		})
		.isInstanceOf(NoSuchElementException.class)
		.hasMessage("Fatal error: password hash should be present if the user was found");
	}
}
