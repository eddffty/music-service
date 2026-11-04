package ru.kirich.musicservice.models.enums;

public enum GenreType {
    Rap("Рэп"),
    Pop("Поп"),
    Rock("Рок");

    private final String title;

    GenreType(String title) {
        this.title = title;
    }

    public String getTitle() {
        return title;
    }
}
