package ru.kirich.musicservice.support;

import org.springframework.test.util.ReflectionTestUtils;
import ru.kirich.musicservice.models.dto.ArtistForm;
import ru.kirich.musicservice.models.dto.ArtistResponse;
import ru.kirich.musicservice.models.entities.Artist;
import ru.kirich.musicservice.models.enums.GenreType;

import java.util.UUID;

public final class ArtistFixtures {
    private static final UUID ARTIST_ID = UUID.fromString("33333333-3333-4333-8333-333333333333");

    private ArtistFixtures() {}

    public static ArtistForm form(String name) {
        ArtistForm form = new ArtistForm();
        form.setNickname(name);
        form.setCountry("Россия");
        form.setListenersQuantity(1200);
        form.setGenre(GenreType.Rap);
        return form;
    }

    public static Artist entity(String nickname) {
        return new Artist(nickname, "Россия", 1200, GenreType.Rap);
    }

    public static Artist artist() {
        Artist artist = entity("Acme");
        ReflectionTestUtils.setField(artist, "id", ARTIST_ID);
        return artist;
    }

    public static ArtistResponse response() {
        return new ArtistResponse(ARTIST_ID, "Acme", "Россия");
    }

    public static String json() {
        return """
                {"nickname":"Acme","country":"Россия","listenersQuantity":1200,"genre":"Rap"}
                """;
    }
}
