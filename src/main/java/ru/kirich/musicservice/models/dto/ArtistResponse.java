package ru.kirich.musicservice.models.dto;

import ru.kirich.musicservice.models.entities.Artist;

import java.util.UUID;

public record ArtistResponse(UUID id, String nickname, String country) {
    public static ArtistResponse from(Artist artist) {
        return new ArtistResponse(artist.getId(), artist.getNickname(), artist.getCountry());
    }
}
