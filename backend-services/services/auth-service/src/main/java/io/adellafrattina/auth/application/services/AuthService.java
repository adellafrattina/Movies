package io.adellafrattina.auth.application.services;

import io.adellafrattina.auth.domain.exceptions.InvalidPasswordException;
import io.adellafrattina.auth.domain.exceptions.RepositoryConnectionException;
import io.adellafrattina.auth.domain.exceptions.UsernameAlreadyExistsException;
import org.springframework.stereotype.Service;

import io.adellafrattina.auth.domain.ports.in.LoginUseCase;
import io.adellafrattina.auth.domain.ports.in.RegisterUserUseCase;
import io.adellafrattina.auth.domain.ports.out.PasswordEncoder;
import io.adellafrattina.auth.domain.ports.out.UserRepository;
import io.adellafrattina.auth.domain.entities.User;
import io.adellafrattina.auth.domain.exceptions.InvalidCredentianlsException;

@Service
public class AuthService implements LoginUseCase, RegisterUserUseCase {

	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;

	public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder) {

		this.userRepository = userRepository;
		this.passwordEncoder = passwordEncoder;
	}

	@Override
	public void register(String username, String email, String password) {

		if (userRepository.findByUsername(username).isPresent())
			throw new UsernameAlreadyExistsException("User name " + username + " already exists");

		if (password.length() < 8)
			throw new InvalidPasswordException("Password must be at least 8 characters");

		String encoded = passwordEncoder.encode(password);
		User user = new User(username, email, encoded);
		userRepository.save(user);
	}

	@Override
	public User login(String username, String password) {

		User user = userRepository.findByUsername(username).orElseThrow(() -> new InvalidCredentianlsException("User not found"));
		if (!passwordEncoder.matches(password, user.getPassword()))
			throw new InvalidCredentianlsException();

		return user;
	}
}
