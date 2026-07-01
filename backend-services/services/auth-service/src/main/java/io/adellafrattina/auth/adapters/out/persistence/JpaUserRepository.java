package io.adellafrattina.auth.adapters.out.persistence;

import java.util.Optional;

import io.adellafrattina.auth.adapters.out.persistence.entities.UserEntity;
import org.springframework.stereotype.Repository;

import io.adellafrattina.auth.domain.ports.out.UserRepository;
import io.adellafrattina.auth.adapters.out.persistence.entities.UserMapper;
import io.adellafrattina.auth.domain.entities.User;

@Repository
public class JpaUserRepository implements UserRepository {

	private final SpringDataUserRepository jpaRepo;

	public JpaUserRepository(SpringDataUserRepository jpaRepo) {

		this.jpaRepo = jpaRepo;
	}

	@Override
	public User save(User user, String password) {

		return UserMapper.toDomain(jpaRepo.save(UserMapper.toEntity(user, password)));
	}

	@Override
	public Optional<User> findByUsername(String username) {

		return jpaRepo.findById(username).map(UserMapper::toDomain);
	}

	@Override
	public Optional<User> findByEmail(String email) {

		return jpaRepo.findByEmail(email).map(UserMapper::toDomain);
	}

	@Override
	public Optional<String> getPasswordFromUsername(String username) {

		return jpaRepo.findById(username).map(UserEntity::getPassword);
	}
}
