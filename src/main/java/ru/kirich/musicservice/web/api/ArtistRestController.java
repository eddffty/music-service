package ru.kirich.musicservice.web.api;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import ru.kirich.musicservice.models.dto.ArtistForm;
import ru.kirich.musicservice.models.dto.ArtistResponse;
import ru.kirich.musicservice.models.dto.PageResponse;
import ru.kirich.musicservice.service.ArtistService;

import java.util.UUID;

@RestController
@RequestMapping(path = "/api/artists", produces = MediaType.APPLICATION_JSON_VALUE)
public class ArtistRestController {
    private final ArtistService artistService;

    public ArtistRestController(ArtistService artistService) {
        this.artistService = artistService;
    }

    @GetMapping
    public PageResponse<ArtistResponse> artists(
            @RequestParam(defaultValue = "0") @Min(0) @Max(1_000_000) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size) {

        var request = PageRequest.of(page, size, Sort.by("nickname").and(Sort.by("id")));
        var result = artistService.allArtistsPaginated(request);

        return new PageResponse<>(
                result.getContent(),
                result.getNumber(),
                result.getSize(),
                result.getTotalElements(),
                result.getTotalPages()
        );
    }

    @GetMapping("/{id}")
    public ArtistResponse artist(@PathVariable UUID id){
        return artistService.artistDetailsById(id);
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ArtistResponse> create(@Valid @RequestBody ArtistForm form) {
        var created = ArtistResponse.from(artistService.addArtist(form));
        var location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();

        return ResponseEntity.created(location).body(created);
    }

    @PostMapping(value = "/{id}/listeners-quantity", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ArtistResponse updateListenersQuantity(@PathVariable UUID id, @RequestBody @Min(0) int listenersQuantity){
        return artistService.updateListenersQuantity(id, listenersQuantity);

    }

    @PutMapping(path = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ArtistResponse replace(@PathVariable UUID id,
                                  @Valid @RequestBody ArtistForm form) {
        return ArtistResponse.from(artistService.updateArtistById(id, form));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id){
        artistService.deleteArtist(id);
        return ResponseEntity.noContent().build();
    }
}
