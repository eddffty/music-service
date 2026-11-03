package ru.kirich.musicservice.service;

import org.springframework.stereotype.Service;
import ru.kirich.musicservice.catalog.ArtistCatalog;
import ru.kirich.musicservice.model.ArtistSummary;
import ru.kirich.musicservice.service.exceptions.ArtistNotFoundException;

import java.util.List;

@Service
public class DefaultArtistService implements ArtistService{
    private final ArtistCatalog artistCatalog;

    public DefaultArtistService(ArtistCatalog artistCatalog) {
        this.artistCatalog = artistCatalog;
    }

    @Override
    public List<ArtistSummary> allArtists() {
        return artistCatalog.findAll();
    }

    @Override
    public ArtistSummary artistDetails(String nickname) {
        return artistCatalog.findAll().stream()
                .filter(artist -> artist.nickname().equals(nickname))
                .findFirst()
                .orElseThrow(() -> new ArtistNotFoundException(nickname));

    }
}
