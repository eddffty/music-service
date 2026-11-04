package ru.kirich.musicservice.models.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import ru.kirich.musicservice.models.enums.GenreType;

@Entity
@Table(name = "artists")
public class Artist extends BaseEntity {

    @Column(nullable = false, unique = true)
    private String nickname;

    @Column(nullable = false)
    private String country;

    @Column(name = "listeners_quantity", nullable = false)
    private int listenersQuantity;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private GenreType genre;

    protected Artist() {
    }

    public Artist(String nickname, String country, int listenersQuantity, GenreType genre) {
        this.nickname = nickname;
        this.country = country;
        this.listenersQuantity = listenersQuantity;
        this.genre = genre;
    }

    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public int getListenersQuantity() {
        return listenersQuantity;
    }

    public void setListenersQuantity(int listenersQuantity) {
        this.listenersQuantity = listenersQuantity;
    }

    public GenreType getGenre() {
        return genre;
    }

    public void setGenre(GenreType genre) {
        this.genre = genre;
    }
}
