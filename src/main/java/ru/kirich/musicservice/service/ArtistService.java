package ru.kirich.musicservice.service;

import ru.kirich.musicservice.models.entities.Artist;
import ru.kirich.musicservice.models.dto.ArtistForm;

import java.util.List;

public interface ArtistService {

    List<Artist> allArtists();

    Artist artistDetails(String nickname);

    Artist addArtist(ArtistForm form);

    Artist updateArtist(String nickname, ArtistForm form);

    void removeArtist(String nickname);
}
