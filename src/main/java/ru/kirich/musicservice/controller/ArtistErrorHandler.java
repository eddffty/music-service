package ru.kirich.musicservice.controller;

import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import ru.kirich.musicservice.service.exceptions.ArtistNotFoundException;

@ControllerAdvice
public class ArtistErrorHandler {

    @ExceptionHandler(ArtistNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String artistNotFound(ArtistNotFoundException exception, Model model) {
        model.addAttribute("errorMessage", exception.getMessage());
        return "error/artist-not-found";
    }
}

