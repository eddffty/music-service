package ru.kirich.musicservice.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.kirich.musicservice.models.entities.Artist;
import ru.kirich.musicservice.models.dto.ArtistForm;
import ru.kirich.musicservice.repositories.ArtistRepository;
import ru.kirich.musicservice.service.exceptions.ArtistAlreadyExistsException;
import ru.kirich.musicservice.service.exceptions.ArtistNotFoundException;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class ArtistServiceImpl implements ArtistService {

    private final ArtistRepository artistRepository;

    public ArtistServiceImpl(ArtistRepository artistRepository) {
        this.artistRepository = artistRepository;
    }

    @Override
    public List<Artist> allArtists() {
        return artistRepository.findAll();
    }

    @Override
    public Artist artistDetails(String nickname) {
        return artistRepository.findByNickname(nickname)
                .orElseThrow(() -> new ArtistNotFoundException(nickname));
    }

    @Override
    @Transactional
    public Artist addArtist(ArtistForm form) {
        String nickname = form.getNickname().trim();
        if (artistRepository.existsByNickname(nickname)) {
            throw new ArtistAlreadyExistsException(nickname);
        }
        Artist artist = new Artist(nickname, form.getCountry().trim(), form.getListenersQuantity(), form.getGenre());
        return artistRepository.saveAndFlush(artist);
    }

    @Override
    @Transactional
    public Artist updateArtist(String nickname, ArtistForm form) {
        Artist artist = artistDetails(nickname);
        String newNickname = form.getNickname().trim();
        if (!nickname.equals(newNickname) && artistRepository.existsByNickname(newNickname)) {
            throw new ArtistAlreadyExistsException(newNickname);
        }
        artist.setNickname(newNickname);
        artist.setCountry(form.getCountry().trim());
        artist.setListenersQuantity(form.getListenersQuantity());
        artist.setGenre(form.getGenre());
        return artistRepository.saveAndFlush(artist);
    }

    @Override
    @Transactional
    public void removeArtist(String nickname) {
        artistRepository.delete(artistDetails(nickname));
    }
}
