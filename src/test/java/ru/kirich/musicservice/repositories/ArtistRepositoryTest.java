package ru.kirich.musicservice.repositories;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import ru.kirich.musicservice.config.JpaAuditingConfiguration;
import ru.kirich.musicservice.support.TestContainersConfiguration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static ru.kirich.musicservice.support.ArtistFixtures.entity;

@DataJpaTest
@Import({TestContainersConfiguration.class, JpaAuditingConfiguration.class})
class ArtistRepositoryTest {
    @Autowired ArtistRepository repository;
    @Autowired JdbcTemplate jdbc;

    @Test
    void migrationsAndSeedAreAvailable() {
        assertThat(repository.findByNickname("Nirvana")).isPresent();
        assertThat(jdbc.queryForObject("select count(*) from flyway_schema_history where success", Integer.class))
                .isEqualTo(4);
    }

    @Test
    void databaseRejectsDuplicateNickname() {
        repository.saveAndFlush(entity("Acme"));
        assertThatThrownBy(() -> repository.saveAndFlush(entity("Acme")))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void databaseRejectsNegativeListenersQuantity() {
        var artist = entity("Acme");
        artist.setListenersQuantity(-1);
        assertThatThrownBy(() -> repository.saveAndFlush(artist))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}
