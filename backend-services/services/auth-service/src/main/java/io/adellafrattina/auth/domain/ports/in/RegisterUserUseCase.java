package io.adellafrattina.auth.domain.ports.in;

public interface RegisterUserUseCase {

	void register(String username, String email, String password);
}
