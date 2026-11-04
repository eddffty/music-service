package ru.kirich.musicservice.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.kirich.musicservice.models.entities.User;

import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<User, UUID> {

    Optional<User> findByUsername(String username);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);
}
