package ru.kirich.musicservice.catalog;

import ru.kirich.musicservice.model.ArtistSummary;

import java.util.List;

public interface ArtistCatalog {
    List<ArtistSummary> findAll();
}
