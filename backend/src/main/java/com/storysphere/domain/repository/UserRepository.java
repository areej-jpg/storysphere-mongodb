package com.storysphere.domain.repository;

import com.storysphere.domain.model.User;

import java.util.Optional;

/**
 * Persistence port for {@link User} aggregates.
 */
public interface UserRepository {

    User save(User user);

    Optional<User> findById(Long id);

    Optional<User> findByEmail(String email);

    Optional<User> findByUsername(String username);

    boolean existsByEmail(String email);

    boolean existsByUsername(String username);
}
