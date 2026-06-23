package io.adellafrattina.auth.domain.entities;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

import io.adellafrattina.testutils.Tags;

@Tag(Tags.AUTH)
@Tag(Tags.QUICK)
class UserTest {

	@Test
	void toStringTest() {

		// SETUP
		final User user = new User("test", "test@test.com", "12345678");

		// EXECUTE
		final String str = user.toString();

		// VERIFY
		assertThat(str).isEqualTo("{" + user.getUsername() + ", " + user.getEmail() + ", " + user.getPassword() + "}");
	}

	@Test
	void userIsEqualToItself() {

		// SETUP
		final User user = new User("test", "test@test.com", "12345678");

		// EXECUTE + VERIFY
		assertThat(user.isEqualTo(user)).isTrue();
	}

	@Test
	void userIsNotEqualToOther() {

		// SETUP
		final User user1 = new User("test1", "test1@test.com", "12345678_1");
		final User user2 = new User("test2", "test2@test.com", "12345678_2");

		// EXECUTE + VERIFY
		assertThat(user1.isEqualTo(user2)).isFalse();
	}

	@Test
	void userIsNotEqualForUsername() {

		// SETUP
		final User user1 = new User("test1", "test@test.com", "12345678");
		final User user2 = new User("test2", "test@test.com", "12345678");

		// EXECUTE + VERIFY
		assertThat(user1.isEqualTo(user2)).isFalse();
	}

	@Test
	void userIsNotEqualForEmail() {

		// SETUP
		final User user1 = new User("test", "test1@test.com", "12345678");
		final User user2 = new User("test", "test2@test.com", "12345678");

		// EXECUTE + VERIFY
		assertThat(user1.isEqualTo(user2)).isFalse();
	}

	@Test
	void userIsNotEqualForPassword() {

		// SETUP
		final User user1 = new User("test", "test@test.com", "12345678_1");
		final User user2 = new User("test", "test@test.com", "12345678_2");

		// EXECUTE + VERIFY
		assertThat(user1.isEqualTo(user2)).isFalse();
	}
}
