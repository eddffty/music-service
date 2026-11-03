package ru.kirich.musicservice.service.exceptions;

public class ArtistNotFoundException extends RuntimeException {
    public ArtistNotFoundException(String nickname) {
        super("Artist not found: " + nickname);
    }
}
