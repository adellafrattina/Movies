package io.adellafrattina.auth.domain.entities;

public class User {

	private final String username;
	private final String password;
	private final String email;

	public User(String username, String email, String password) {

		this.username = username;
		this.email = email;
		this.password = password;
	}

	public String getUsername() {

		return username;
	}

	public String getPassword() {

		return password;
	}

	public String getEmail() {

		return email;
	}

	@Override
	public String toString() {

		return "{" + username + ", " + email + ", " + password + "}";
	}

	public boolean isEqualTo(User other) {

		return
				this.username.equals(other.username) &&
				this.email.equals(other.email) &&
				this.password.equals(other.password);
	}
}
