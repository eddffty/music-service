package ru.kirich.musicservice.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.kirich.musicservice.models.entities.Role;
import ru.kirich.musicservice.models.enums.UserRoles;

import java.util.Optional;
import java.util.UUID;

public interface RoleRepository extends JpaRepository<Role, UUID> {
    Optional<Role> findByName(UserRoles name);
}
