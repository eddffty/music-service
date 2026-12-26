package ru.kirich.musicservice.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.kirich.musicservice.models.entities.Artist;

import java.util.Optional;
import java.util.UUID;

public interface ArtistRepository extends JpaRepository<Artist, UUID> {

    Optional<Artist> findByNickname(String nickname);

    boolean existsByNicknameIgnoreCase(String nickname);
}
