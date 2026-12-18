package com.example.service.repository;

import com.example.service.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUuid(UUID uuid);

    boolean existsByUsernameAndUuidNot(
            String username,
            UUID uuid
    );
    Optional<User> findByEmail(String email);

    boolean existsByUsername(String username);

    Optional<User> findByEmailAndUuid(String email, UUID uuid);
//    User findByEmail(String email);
}

