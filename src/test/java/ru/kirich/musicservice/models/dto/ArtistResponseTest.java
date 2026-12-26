package ru.kirich.musicservice.models.dto;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static ru.kirich.musicservice.support.ArtistFixtures.artist;

class ArtistResponseTest {
    @Test
    void responsePreservesIdentifierNicknameAndCountry() {
        var source = artist();
        var result = ArtistResponse.from(source);
        assertThat(result.id()).isEqualTo(source.getId());
        assertThat(result.nickname()).isEqualTo(source.getNickname());
        assertThat(result.country()).isEqualTo(source.getCountry());
    }
}
