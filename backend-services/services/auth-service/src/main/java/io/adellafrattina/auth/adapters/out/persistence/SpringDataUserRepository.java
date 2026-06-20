package io.adellafrattina.auth.adapters.out.persistence;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import io.adellafrattina.auth.adapters.out.persistence.entities.UserEntity;

public interface SpringDataUserRepository extends JpaRepository<UserEntity, String> {

	Optional<UserEntity> findByEmail(String email);
}
