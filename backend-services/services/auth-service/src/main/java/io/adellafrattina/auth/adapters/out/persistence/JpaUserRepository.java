package io.adellafrattina.auth.adapters.out.persistence;

import java.util.Optional;

import org.springframework.stereotype.Repository;
import org.springframework.orm.jpa.JpaSystemException;
import org.springframework.dao.DataAccessResourceFailureException;

import io.adellafrattina.auth.domain.ports.out.UserRepository;
import io.adellafrattina.auth.adapters.out.persistence.entities.UserMapper;
import io.adellafrattina.auth.domain.entities.User;
import io.adellafrattina.auth.domain.exceptions.RepositoryConnectionException;

@Repository
public class JpaUserRepository implements UserRepository {

	private final SpringDataUserRepository jpaRepo;

	public JpaUserRepository(SpringDataUserRepository jpaRepo) {

		this.jpaRepo = jpaRepo;
	}

	@Override
	public User save(User user) {

		try {

			return UserMapper.toDomain(jpaRepo.save(UserMapper.toEntity(user)));
		}

		catch (DataAccessResourceFailureException e) {

			throw new RepositoryConnectionException(e.getMessage());
		}

		catch (JpaSystemException e) {

			throw new RepositoryConnectionException();
		}
	}

	@Override
	public Optional<User> findByUsername(String username) {

		return jpaRepo.findById(username).map(UserMapper::toDomain);
	}

	@Override
	public Optional<User> findByEmail(String email) {

		return jpaRepo.findByEmail(email).map(UserMapper::toDomain);
	}
}
