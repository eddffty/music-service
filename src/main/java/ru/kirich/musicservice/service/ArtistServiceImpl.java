package ru.kirich.musicservice.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.kirich.musicservice.models.dto.ArtistResponse;
import ru.kirich.musicservice.models.entities.Artist;
import ru.kirich.musicservice.models.dto.ArtistForm;
import ru.kirich.musicservice.repositories.ArtistRepository;
import ru.kirich.musicservice.service.exceptions.ArtistAlreadyExistsException;
import ru.kirich.musicservice.service.exceptions.ArtistNotFoundException;

import java.util.List;
import java.util.UUID;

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
    public ArtistResponse artistDetailsById(UUID id) {
        return artistRepository.findById(id)
                .map(ArtistResponse::from)
                .orElseThrow(() -> new ArtistNotFoundException(id.toString()));
    }

    @Override
    @Transactional
    public ArtistResponse updateListenersQuantity(UUID artistId, int newQuantity){
        Artist artist = artistRepository.findById(artistId).orElseThrow(() -> new ArtistNotFoundException(artistId.toString()));
        if(newQuantity < 0){
            throw new IllegalArgumentException("Число слушателей не должно быть отрицательным");
        } else {
            artist.setListenersQuantity(newQuantity);
            artistRepository.saveAndFlush(artist);
        }

        return new ArtistResponse(artist.getId(), artist.getNickname(), artist.getCountry());
    }

    @Override
    @Transactional
    public Artist addArtist(ArtistForm form) {
        String nickname = form.getNickname().trim();
        if (artistRepository.existsByNicknameIgnoreCase(nickname)) {
            throw new ArtistAlreadyExistsException(nickname);
        }
        Artist artist = new Artist(nickname, form.getCountry().trim(), form.getListenersQuantity(), form.getGenre());
        return artistRepository.saveAndFlush(artist);
    }

    @Override
    public Page<ArtistResponse> allArtistsPaginated(Pageable pageable) {
        return artistRepository.findAll(pageable).map(ArtistResponse::from);
    }

    @Override
    @Transactional
    public Artist updateArtist(String nickname, ArtistForm form) {
        return applyArtistUpdate(artistDetails(nickname), form);
    }

    @Override
    @Transactional
    public Artist updateArtistById(UUID id, ArtistForm form) {
        Artist artist = artistRepository.findById(id)
                .orElseThrow(() -> new ArtistNotFoundException(id.toString()));

        return applyArtistUpdate(artist, form);
    }

    private Artist applyArtistUpdate(Artist artist, ArtistForm form) {
        String newNickname = form.getNickname().trim();
        if (!artist.getNickname().equalsIgnoreCase(newNickname)
                && artistRepository.existsByNicknameIgnoreCase(newNickname)) {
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

    @Override
    @Transactional
    public void deleteArtist(UUID id) {
        Artist artist = artistRepository.findById(id)
                .orElseThrow(() -> new ArtistNotFoundException(id.toString()));
        artistRepository.delete(artist);
    }
}
