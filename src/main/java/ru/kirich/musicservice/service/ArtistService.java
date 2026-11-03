package ru.kirich.musicservice.service;

import ru.kirich.musicservice.model.ArtistSummary;

import java.util.List;

public interface ArtistService {

    List<ArtistSummary> allArtists();

    ArtistSummary artistDetails(String nickname);
}
