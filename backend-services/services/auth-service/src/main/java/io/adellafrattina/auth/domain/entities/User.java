package io.adellafrattina.auth.domain.entities;

import org.jspecify.annotations.NonNull;

public record User(String username, String email, String password) {

	@Override
	public @NonNull String toString() {

		return "{" + username + ", " + email + ", " + password + "}";
	}

	public boolean isEqualTo(@NonNull User other) {

		return
				this.username.equals(other.username) &&
				this.email.equals(other.email) &&
				this.password.equals(other.password);
	}
}
