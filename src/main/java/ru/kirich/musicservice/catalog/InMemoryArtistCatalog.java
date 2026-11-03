package ru.kirich.musicservice.catalog;

import org.springframework.stereotype.Repository;
import ru.kirich.musicservice.model.ArtistSummary;

import java.util.List;


@Repository
public class InMemoryArtistCatalog implements ArtistCatalog {
    private final List<ArtistSummary> artists = List.of(
            new ArtistSummary("The Weekend", 112000001, "USA"),
            new ArtistSummary("темный принц", 750987, "Russia"),
            new ArtistSummary("Nirvana", 35245602, "USA"),
            new ArtistSummary("EsDeeKid", 18502344, "UK")
    );


    @Override
    public List<ArtistSummary> findAll() {
        return artists;
    }
}
