package ru.kirich.musicservice.service.exceptions;

public class ArtistAlreadyExistsException extends RuntimeException {
    public ArtistAlreadyExistsException(String nickname) {
        super("Артист '" + nickname + "' уже существует");
    }
}
