package io.adellafrattina.auth.domain.entities;

import org.jspecify.annotations.NonNull;

public record User(String username, String email) {

	@Override
	public @NonNull String toString() {

		return "{" + username + ", " + email + "}";
	}

	public boolean isEqualTo(@NonNull User other) {

		return
				this.username.equals(other.username) &&
				this.email.equals(other.email);
	}
}
