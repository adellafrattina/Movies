package io.adellafrattina.auth.adapters.out.persistence;

import java.util.Optional;

import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.orm.jpa.JpaSystemException;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.Mock;
import org.mockito.Mockito;

import io.adellafrattina.auth.domain.entities.User;
import io.adellafrattina.auth.adapters.out.persistence.entities.UserEntity;
import io.adellafrattina.auth.adapters.out.persistence.entities.UserMapper;
import io.adellafrattina.auth.domain.exceptions.RepositoryConnectionException;
import io.adellafrattina.testutils.Tags;

@ExtendWith(MockitoExtension.class)
@Tag(Tags.AUTH)
@Tag(Tags.QUICK)
class JpaUserRepositoryTest {

	@Mock
	private SpringDataUserRepository jpaRepo;

	@InjectMocks
	private JpaUserRepository userRepository;

	@Test
	void saveSucceeds() {

		// SETUP
		final User user = new User("test", "test@test.com");
		final String password = "12345678";
		Mockito.when(jpaRepo.save(Mockito.any(UserEntity.class))).thenReturn(UserMapper.toEntity(user, password));

		// EXECUTE
		final User savedUser = userRepository.save(user, password);

		// VERIFY
		Mockito.verify(jpaRepo).save(Mockito.any(UserEntity.class));
		assertThat(savedUser.isEqualTo(user)).isTrue();
	}

	@Test
	@Tag(Tags.EXCEPTION)
	void saveFailsForDataAccessResourceFailureException() {

		// SETUP
		final User user = new User("test", "test@test.com");
		Mockito.when(jpaRepo.save(Mockito.any(UserEntity.class))).thenThrow(new DataAccessResourceFailureException("DataAccessResourceFailureException"));

		// VERIFY
		assertThatThrownBy(() -> {

			// EXECUTE
			userRepository.save(user, "12345678");
			Mockito.verify(jpaRepo).save(Mockito.any(UserEntity.class));

		})
		.isInstanceOf(RepositoryConnectionException.class)
		.hasMessage("DataAccessResourceFailureException");
	}

	@Test
	@Tag(Tags.EXCEPTION)
	void saveFailsForJpaSystemException() {

		// SETUP
		final User user = new User("test", "test@test.com");
		Mockito.when(jpaRepo.save(Mockito.any(UserEntity.class))).thenThrow(new JpaSystemException(new RuntimeException()));

		// VERIFY
		assertThatThrownBy(() -> {

			// EXECUTE
			userRepository.save(user, "12345678");
			Mockito.verify(jpaRepo).save(Mockito.any(UserEntity.class));

		})
		.isInstanceOf(RepositoryConnectionException.class);
	}

	@Test
	void findByUsernameReturnsUser() {

		// SETUP
		final String username = "test";
		Mockito.when(jpaRepo.findById(username)).thenReturn(Optional.of(new UserEntity(username, "test@test.com", "12345678")));

		// EXECUTE
		final Optional<User> user = userRepository.findByUsername(username);

		// VERIFY
		Mockito.verify(jpaRepo).findById(username);
		assertThat(user).isPresent();
		assertThat(user.get().username()).isEqualTo(username);
	}

	@Test
	void findByUsernameDoesNotReturnAnyUsers() {

		// SETUP
		final String username = "test";
		Mockito.when(jpaRepo.findById(username)).thenReturn(Optional.empty());

		// EXECUTE
		final Optional<User> user = userRepository.findByUsername(username);

		// VERIFY
		Mockito.verify(jpaRepo).findById(username);
		assertThat(user).isNotPresent();
	}

	@Test
	void findByEmailReturnsUser() {

		// SETUP
		final String email = "test@test.com";
		Mockito.when(jpaRepo.findByEmail(email)).thenReturn(Optional.of(new UserEntity("test", email, "12345678")));

		// EXECUTE
		final Optional<User> user = userRepository.findByEmail(email);

		// VERIFY
		Mockito.verify(jpaRepo).findByEmail(email);
		assertThat(user).isPresent();
		assertThat(user.get().email()).isEqualTo(email);
	}

	@Test
	void findByEmailDoesNotReturnAnyUsers() {

		// SETUP
		final String email = "test@test.com";
		Mockito.when(jpaRepo.findByEmail(email)).thenReturn(Optional.empty());

		// EXECUTE
		final Optional<User> user = userRepository.findByEmail(email);

		// VERIFY
		Mockito.verify(jpaRepo).findByEmail(email);
		assertThat(user).isNotPresent();
	}
}
