package io.adellafrattina.auth.domain.ports.in;

import io.adellafrattina.auth.domain.entities.User;

public interface LoginUseCase {

	User login(String username, String password);
}
