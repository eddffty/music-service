package ru.kirich.musicservice.services;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.kirich.musicservice.models.entities.Artist;
import ru.kirich.musicservice.models.enums.GenreType;
import ru.kirich.musicservice.repositories.ArtistRepository;
import ru.kirich.musicservice.service.ArtistService;
import ru.kirich.musicservice.service.ArtistServiceImpl;
import ru.kirich.musicservice.service.exceptions.ArtistAlreadyExistsException;
import ru.kirich.musicservice.service.exceptions.ArtistNotFoundException;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static ru.kirich.musicservice.support.ArtistFixtures.entity;
import static ru.kirich.musicservice.support.ArtistFixtures.form;

@ExtendWith(MockitoExtension.class)
class ArtistServiceTest {

    @Mock
    ArtistRepository repository;

    @Test
    void duplicateNameDoesNotReachSave() {
        when(repository.existsByNicknameIgnoreCase("Acme")).thenReturn(true);
        ArtistService service = new ArtistServiceImpl(repository);
        assertThatThrownBy(() -> service.addArtist(form("Acme")))
                .isInstanceOf(ArtistAlreadyExistsException.class);
        verify(repository, never()).saveAndFlush(any());
    }

    @Test
    void nicknameCaseCanBeChanged() {
        UUID id = UUID.randomUUID();
        when(repository.findById(id)).thenReturn(Optional.of(entity("acme")));
        lenient().when(repository.existsByNicknameIgnoreCase("Acme")).thenReturn(true);
        lenient().when(repository.saveAndFlush(any(Artist.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        ArtistService service = new ArtistServiceImpl(repository);

        var result = service.updateArtistById(id, form("Acme"));

        assertThat(result.getNickname()).isEqualTo("Acme");
    }

    @Test
    void missingIdentifierHasDomainError() {
        UUID id = UUID.randomUUID();
        when(repository.findById(id)).thenReturn(Optional.empty());
        ArtistService service = new ArtistServiceImpl(repository);
        assertThatThrownBy(() -> service.artistDetailsById(id))
                .isInstanceOf(ArtistNotFoundException.class);
    }

    @Test
    void validFormPreservesAllFields() {
        ArtistService service = new ArtistServiceImpl(repository);
        when(repository.saveAndFlush(any(Artist.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        var result = service.addArtist(form("  Acme  "));
        assertThat(result.getNickname()).isEqualTo("Acme");
        assertThat(result.getGenre()).isEqualTo(GenreType.Rap);
        assertThat(result.getCountry()).isEqualTo("Россия");
        assertThat(result.getListenersQuantity()).isEqualTo(1200);
        verify(repository).saveAndFlush(same(result));
    }
}
