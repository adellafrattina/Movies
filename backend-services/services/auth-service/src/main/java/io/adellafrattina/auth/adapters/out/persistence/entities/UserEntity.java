package io.adellafrattina.auth.adapters.out.persistence.entities;

import jakarta.persistence.Id;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "users")
public class UserEntity {

	@Id
	private String username;
	private String email;
	private String password;

	public UserEntity() {}

	public UserEntity(String username, String email, String password) {

		this.username = username;
		this.email = email;
		this.password = password;
	}

	public String getUsername() {

		return username;
	}

	public String getEmail() {

		return email;
	}

	public String getPassword() {

		return password;
	}

	public void setUsername(String username) {

		this.username = username;
	}

	public void setEmail(String email) {

		this.email = email;
	}

	public void setPassword(String password) {

		this.password = password;
	}
}
