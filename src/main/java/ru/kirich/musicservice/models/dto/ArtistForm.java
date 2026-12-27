package ru.kirich.musicservice.models.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import ru.kirich.musicservice.models.enums.GenreType;

public class ArtistForm {

    @NotBlank(message = "Укажите псевдоним")
    @Size(max = 255)
    private String nickname;

    @NotBlank(message = "Укажите страну")
    @Size(max = 255)
    private String country;

    @Min(value = 0, message = "Количество слушателей не может быть отрицательным")
    @NotNull(message = "Укажите количество слушателей")
    private Integer listenersQuantity;

    @NotNull(message = "Выберите жанр")
    private GenreType genre;

    public String getNickname() { return nickname; }
    public void setNickname(String nickname) { this.nickname = nickname; }
    public String getCountry() { return country; }
    public void setCountry(String country) { this.country = country; }
    public Integer getListenersQuantity() { return listenersQuantity; }
    public void setListenersQuantity(Integer listenersQuantity) { this.listenersQuantity = listenersQuantity; }
    public GenreType getGenre() { return genre; }
    public void setGenre(GenreType genre) { this.genre = genre; }
}
