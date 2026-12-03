package ru.kirich.musicservice.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import ru.kirich.musicservice.models.dto.ArtistResponse;
import ru.kirich.musicservice.models.entities.Artist;
import ru.kirich.musicservice.models.dto.ArtistForm;
import java.util.List;
import java.util.UUID;

public interface ArtistService {

    List<Artist> allArtists();

    Artist artistDetails(String nickname);

    ArtistResponse artistDetailsById(UUID id);

    Artist addArtist(ArtistForm form);

    Page<ArtistResponse> allArtistsPaginated(Pageable pageable);

    Artist updateArtist(String nickname, ArtistForm form);

    Artist updateArtistById(UUID id, ArtistForm form);

    ArtistResponse updateListenersQuantity(UUID artistId, int newQuantity);

    void removeArtist(String nickname);

    void deleteArtist(UUID id);
}
