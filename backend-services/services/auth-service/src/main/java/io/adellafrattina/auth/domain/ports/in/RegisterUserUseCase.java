package io.adellafrattina.auth.domain.ports.in;

public interface RegisterUserUseCase {

	void register(String userid, String email, String password);
}
